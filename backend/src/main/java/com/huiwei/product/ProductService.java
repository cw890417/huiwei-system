package com.huiwei.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.huiwei.common.exception.BusinessException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商品业务逻辑服务类。
 * <p>
 * 负责商品和商品分类两部分的业务逻辑处理：
 * </p>
 *
 * <h3>商品相关：</h3>
 * <ul>
 *   <li>分页查询（支持按名称和分类筛选）</li>
 *   <li>按 ID 查询、新增、更新、删除</li>
 *   <li>Excel 批量导入</li>
 * </ul>
 *
 * <h3>分类相关：</h3>
 * <ul>
 *   <li>查询所有分类列表（按排序字段升序）</li>
 *   <li>新增、更新、删除分类</li>
 * </ul>
 */
@Service
public class ProductService {

    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;

    /**
     * 构造器注入 ProductMapper 和 CategoryMapper。
     *
     * @param productMapper  商品 MyBatis-Plus Mapper
     * @param categoryMapper 分类 MyBatis-Plus Mapper
     */
    public ProductService(ProductMapper productMapper, CategoryMapper categoryMapper) {
        this.productMapper = productMapper;
        this.categoryMapper = categoryMapper;
    }

    // ================================================================
    // 商品相关业务
    // ================================================================

    /**
     * 分页查询商品列表。
     * <p>
     * 支持按商品名称进行模糊搜索，按分类 ID 进行精确过滤，
     * 结果按更新时间倒序排列。
     * </p>
     *
     * @param page       页码，从 1 开始
     * @param size       每页记录数
     * @param keyword    搜索关键词，匹配商品名称（可选）
     * @param categoryId 分类 ID 过滤（可选）
     * @return 分页结果，包含当前页商品列表和总条数
     */
    public IPage<Product> page(int page, int size, String keyword, Long categoryId) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Product::getName, keyword);
        }
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        wrapper.orderByDesc(Product::getUpdatedAt);
        IPage<Product> result = productMapper.selectPage(new Page<>(page, size), wrapper);

        // 填充分类名称：收集所有 categoryId，批量查询后映射到 product
        List<Long> catIds = result.getRecords().stream()
                .map(Product::getCategoryId)
                .filter(id -> id != null)
                .distinct()
                .toList();
        if (!catIds.isEmpty()) {
            Map<Long, String> nameMap = categoryMapper.selectBatchIds(catIds).stream()
                    .collect(Collectors.toMap(Category::getId, Category::getName));
            result.getRecords().forEach(p -> {
                if (p.getCategoryId() != null) {
                    p.setCategoryName(nameMap.getOrDefault(p.getCategoryId(), ""));
                }
            });
        }
        return result;
    }

    /**
     * 根据 ID 查询单个商品。
     *
     * @param id 商品主键 ID
     * @return 商品实体
     * @throws BusinessException 如果商品不存在
     */
    public Product getById(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) throw new BusinessException("商品不存在");
        // 填充分类名称
        if (product.getCategoryId() != null) {
            Category cat = categoryMapper.selectById(product.getCategoryId());
            if (cat != null) product.setCategoryName(cat.getName());
        }
        return product;
    }

    /**
     * 新增商品。
     *
     * @param product 商品实体（ID 为空，由数据库自增生成）
     * @return 插入后的商品实体（包含自增生成的 ID）
     */
    public Product create(Product product) {
        validateRequired(product);
        checkDuplicateCode(product.getCode(), null);
        productMapper.insert(product);
        return product;
    }

    /**
     * 更新商品信息。
     * <p>
     * 先校验 ID 是否存在，然后设置 ID 后执行更新。
     * </p>
     *
     * @param id      要更新的商品主键 ID
     * @param product 包含更新字段的商品实体
     * @return 更新后的商品实体
     * @throws BusinessException 如果商品不存在
     */
    public Product update(Long id, Product product) {
        getById(id);
        validateRequired(product);
        checkDuplicateCode(product.getCode(), id);
        product.setId(id);
        productMapper.updateById(product);
        return product;
    }

    /**
     * 删除商品。
     * <p>
     * 先校验 ID 是否存在，然后执行物理删除。
     * </p>
     *
     * @param id 要删除的商品主键 ID
     * @throws BusinessException 如果商品不存在
     */
    public void delete(Long id) {
        getById(id);
        productMapper.deleteById(id);
    }

    /**
     * 批量删除商品。
     *
     * @param ids 要删除的商品 ID 列表
     * @return 删除的条数
     * @throws BusinessException 如果 ID 列表为空
     */
    @Transactional
    public int batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("请选择要删除的商品");
        }
        return productMapper.deleteBatchIds(ids);
    }

    /**
     * 从 Excel 文件批量导入商品信息。
     * <p>
     * 每次导入都会新增记录（不做去重更新），适用于初次批量导入或补充新增场景。
     * </p>
     *
     * <h3>Excel 列映射规则（第 0 列开始）：</h3>
     * <ol>
     *   <li>列 0：商品名称（必填）</li>
     *   <li>列 1：商品编码（必填）</li>
     *   <li>列 2：规格</li>
     *   <li>列 3：单位</li>
     *   <li>列 4：价格</li>
     *   <li>列 5：分类ID（必填，对应 categories 表的主键）</li>
     * </ol>
     *
     * @param file 前端上传的 MultipartFile（Excel .xlsx 文件）
     * @return 成功导入的记录条数
     * @throws BusinessException 如果必填字段为空、分类不存在或 Excel 解析失败
     */
    @Transactional
    public int importFromExcel(MultipartFile file) {
        try (InputStream is = file.getInputStream(); Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            int count = 0;
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                // 读取必填列：名称、编号、分类ID
                String name = getCellString(row, 0);
                if (name.isEmpty()) continue;
                String code = getCellString(row, 1);
                if (code.isEmpty()) throw new BusinessException("第" + (i + 1) + "行：编号不能为空");
                String categoryIdStr = getCellString(row, 5);
                if (categoryIdStr.isEmpty()) throw new BusinessException("第" + (i + 1) + "行：分类ID不能为空");
                // 校验分类是否存在
                long categoryId;
                try {
                    categoryId = Long.parseLong(categoryIdStr);
                } catch (NumberFormatException e) {
                    throw new BusinessException("第" + (i + 1) + "行：分类ID格式错误");
                }
                Category cat = categoryMapper.selectById(categoryId);
                if (cat == null) throw new BusinessException("第" + (i + 1) + "行：分类ID「" + categoryId + "」不存在");
                // 校验编号唯一性
                checkDuplicateCode(code, null);
                // 构建商品实体
                Product product = new Product();
                product.setName(name);
                product.setCode(code);
                product.setSpec(getCellString(row, 2));
                product.setUnit(getCellString(row, 3));
                product.setCategoryId(categoryId);
                String priceStr = getCellString(row, 4);
                if (!priceStr.isEmpty()) product.setPrice(new BigDecimal(priceStr));
                productMapper.insert(product);
                count++;
            }
            return count;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("Excel解析失败: " + e.getMessage());
        }
    }

    /**
     * 将商品数据导出为 Excel 字节数组。
     * <p>
     * 支持按关键词（商品名称）和分类 ID 过滤导出范围。
     * 包含分类名称联表填充，导出的 Excel 第一行为中文表头。
     * </p>
     *
     * <h3>导出列顺序：</h3>
     * <ol>
     *   <li>编号</li>
     *   <li>商品名称</li>
     *   <li>规格</li>
     *   <li>单位</li>
     *   <li>分类</li>
     *   <li>售价</li>
     *   <li>成本价</li>
     * </ol>
     *
     * @param keyword    搜索关键词，匹配商品名称（可选）
     * @param categoryId 分类 ID 过滤（可选）
     * @return Excel 文件的字节数组，可直接写入 HTTP 响应体
     * @throws BusinessException 如果 Excel 生成失败
     */
    public byte[] exportToExcel(String keyword, Long categoryId) {
        // 第一步：查询所有符合条件的商品
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Product::getName, keyword);
        }
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        wrapper.orderByDesc(Product::getUpdatedAt);
        List<Product> products = productMapper.selectList(wrapper);

        // 批量填充分类名称
        List<Long> catIds = products.stream()
                .map(Product::getCategoryId)
                .filter(id -> id != null)
                .distinct()
                .toList();
        Map<Long, String> nameMap = Map.of();
        if (!catIds.isEmpty()) {
            nameMap = categoryMapper.selectBatchIds(catIds).stream()
                    .collect(Collectors.toMap(Category::getId, Category::getName));
        }
        final Map<Long, String> finalNameMap = nameMap;

        // 第二步：创建 Excel 工作簿并写入数据
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("商品信息");
            Row header = sheet.createRow(0);
            String[] headers = {"编号", "商品名称", "规格", "单位", "分类", "售价", "成本价"};
            for (int i = 0; i < headers.length; i++) {
                header.createCell(i).setCellValue(headers[i]);
            }

            // 为分类列（第4列，0-indexed）添加下拉数据校验，限定只能选择已有的分类名称
            List<String> categoryNames = categoryMapper.selectList(
                    new LambdaQueryWrapper<Category>().orderByAsc(Category::getSortOrder)
            ).stream().map(Category::getName).collect(Collectors.toList());
            if (!categoryNames.isEmpty()) {
                DataValidationHelper dvHelper = sheet.getDataValidationHelper();
                DataValidationConstraint constraint = dvHelper.createExplicitListConstraint(
                        categoryNames.toArray(new String[0]));
                CellRangeAddressList addressList = new CellRangeAddressList(1, 5000, 4, 4);
                DataValidation validation = dvHelper.createValidation(constraint, addressList);
                validation.setShowErrorBox(true);
                validation.createErrorBox("输入错误", "请从下拉列表中选择分类");
                sheet.addValidationData(validation);
            }

            for (int i = 0; i < products.size(); i++) {
                Product p = products.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(p.getCode() != null ? p.getCode() : "");
                row.createCell(1).setCellValue(p.getName() != null ? p.getName() : "");
                row.createCell(2).setCellValue(p.getSpec() != null ? p.getSpec() : "");
                row.createCell(3).setCellValue(p.getUnit() != null ? p.getUnit() : "");
                row.createCell(4).setCellValue(p.getCategoryId() != null ? finalNameMap.getOrDefault(p.getCategoryId(), "") : "");
                Cell priceCell = row.createCell(5);
                priceCell.setCellValue(p.getPrice() != null ? p.getPrice().doubleValue() : 0);
                Cell costCell = row.createCell(6);
                costCell.setCellValue(p.getCostPrice() != null ? p.getCostPrice().doubleValue() : 0);
            }
            workbook.write(os);
            return os.toByteArray();
        } catch (Exception e) {
            throw new BusinessException("导出Excel失败: " + e.getMessage());
        }
    }

    /**
     * 校验商品必填字段：名称、编号、分类均不能为空。
     *
     * @param product 商品实体
     * @throws BusinessException 如果任一必填字段为空
     */
    private void validateRequired(Product product) {
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new BusinessException("商品名称不能为空");
        }
        if (product.getCode() == null || product.getCode().trim().isEmpty()) {
            throw new BusinessException("编号不能为空");
        }
        if (product.getCategoryId() == null) {
            throw new BusinessException("请选择分类");
        }
    }

    /**
     * 检查商品编号是否重复。
     *
     * @param code      商品编号
     * @param excludeId 排除的商品 ID（更新时排除自身）
     * @throws BusinessException 如果编号已存在
     */
    private void checkDuplicateCode(String code, Long excludeId) {
        if (code == null || code.isEmpty()) return;
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getCode, code);
        if (excludeId != null) {
            wrapper.ne(Product::getId, excludeId);
        }
        if (productMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("商品编号「" + code + "」已存在，请使用其他编号");
        }
    }

    // ================================================================
    // 分类相关业务
    // ================================================================

    /**
     * 查询所有商品分类，按排序字段升序排列。
     * <p>
     * 此方法返回全量分类列表（不分页），供前端下拉选择等场景使用。
     * </p>
     *
     * @return 所有分类列表，按 sortOrder 升序
     */
    public List<Category> listCategories() {
        // 按 sortOrder 升序查询所有分类
        return categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().orderByAsc(Category::getSortOrder));
    }

    /**
     * 新增商品分类。
     *
     * @param category 分类实体
     * @return 插入后的分类实体（包含自增生成的 ID）
     */
    public Category createCategory(Category category) {
        categoryMapper.insert(category);
        return category;
    }

    /**
     * 更新商品分类。
     * <p>
     * 先校验分类是否存在，然后设置 ID 后执行更新。
     * </p>
     *
     * @param id       要更新的分类主键 ID
     * @param category 包含更新字段的分类实体
     * @return 更新后的分类实体
     * @throws BusinessException 如果分类不存在
     */
    public Category updateCategory(Long id, Category category) {
        // 校验分类是否存在
        Category existing = categoryMapper.selectById(id);
        if (existing == null) throw new BusinessException("分类不存在");
        // 确保使用路径参数中的 ID
        category.setId(id);
        categoryMapper.updateById(category);
        return category;
    }

    /**
     * 删除商品分类。
     * <p>
     * 注意：本方法未校验该分类下是否还有商品，直接执行删除。
     * 如果数据库建有外键约束或无相关产品，删除才能成功。
     * </p>
     *
     * @param id 要删除的分类主键 ID
     */
    public void deleteCategory(Long id) {
        categoryMapper.deleteById(id);
    }

    /**
     * 从 Excel 单元格读取字符串值（辅助方法）。
     * <p>
     * 支持 STRING 和 NUMERIC 两种单元格类型。
     * 对于 NUMERIC 类型，如果数值恰好是整数，则按整数格式输出，
     * 否则保留原始小数字符串形式，避免展示错误（如 1.5 变成 "1"）。
     * </p>
     *
     * @param row 当前行对象
     * @param col 列索引（从 0 开始）
     * @return 单元格字符串值，null 返回空字符串
     */
    private String getCellString(Row row, int col) {
        Cell cell = row.getCell(col);
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            // 字符串类型：去除首尾空格
            case STRING -> cell.getStringCellValue().trim();
            // 数值类型：判断是否为整数，整数不显示小数点，小数保留原样
            case NUMERIC -> {
                double v = cell.getNumericCellValue();
                // 如果数值是整数（如 5.0 == 5L），去掉 .0 尾缀
                yield v == (long) v ? String.valueOf((long) v) : String.valueOf(v);
            }
            // 其他类型统一返回空字符串
            default -> "";
        };
    }
}
