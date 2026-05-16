package com.huiwei.leader;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.huiwei.common.exception.BusinessException;
import com.huiwei.dict.SysDictMapper;
import com.huiwei.dict.SysDict;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.stream.Collectors;
import java.util.List;

/**
 * 团长业务逻辑服务类。
 * <p>
 * 提供团长的分页查询、按 ID 查询、新增、更新、删除等基础 CRUD 操作，
 * 以及 Excel 批量导入和导出的高级功能。
 * </p>
 *
 * <p>核心业务规则：</p>
 * <ul>
 *   <li>分页查询支持按姓名模糊搜索和配送方式过滤</li>
 *   <li>Excel 导入按姓名去重：已存在的团长做更新，不存在的做新增（upsert 策略）</li>
 *   <li>Excel 导出可指定关键词和配送方式筛选</li>
 * </ul>
 */
@Service
public class LeaderService {

    private final LeaderMapper leaderMapper;
    private final SysDictMapper sysDictMapper;

    /**
     * 构造器注入 LeaderMapper 和 SysDictMapper。
     *
     * @param leaderMapper  MyBatis-Plus 团长 Mapper
     * @param sysDictMapper 系统字典 Mapper（用于校验配送方式等字典值）
     */
    public LeaderService(LeaderMapper leaderMapper, SysDictMapper sysDictMapper) {
        this.leaderMapper = leaderMapper;
        this.sysDictMapper = sysDictMapper;
    }

    /**
     * 分页查询团长列表。
     * <p>
     * 支持按姓名（keyword）进行模糊匹配，按配送方式（deliveryType）精确过滤，
     * 结果按更新时间倒序排列。
     * </p>
     *
     * @param page         页码，从 1 开始
     * @param size         每页记录数
     * @param keyword      搜索关键词，匹配团长姓名（可选）
     * @param deliveryType 配送方式过滤条件（可选）
     * @return 分页结果，包含当前页记录列表和总条数等信息
     */
    public IPage<Leader> page(int page, int size, String keyword, String deliveryType) {
        // 构建 MyBatis-Plus 条件查询包装器
        LambdaQueryWrapper<Leader> wrapper = new LambdaQueryWrapper<>();
        // 如果传入了关键词，按姓名模糊匹配
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Leader::getName, keyword);
        }
        // 如果传入了配送方式，精确匹配
        if (deliveryType != null && !deliveryType.isEmpty()) {
            wrapper.eq(Leader::getDeliveryType, deliveryType);
        }
        // 按更新时间倒序，最新修改的排在前面
        wrapper.orderByDesc(Leader::getUpdatedAt);
        // 执行分页查询
        return leaderMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /**
     * 根据 ID 查询单个团长。
     *
     * @param id 团长主键 ID
     * @return 团长实体
     * @throws BusinessException 如果团长不存在
     */
    public Leader getById(Long id) {
        Leader leader = leaderMapper.selectById(id);
        // 数据不存在时抛出业务异常，由全局异常处理器统一处理
        if (leader == null) throw new BusinessException("团长不存在");
        return leader;
    }

    /**
     * 新增团长。
     *
     * @param leader 团长实体（ID 为空，由数据库自增生成）
     * @return 插入后的团长实体（包含自增生成的 ID）
     */
    public Leader create(Leader leader) {
        validateRequired(leader);
        leaderMapper.insert(leader);
        return leader;
    }

    /**
     * 更新团长信息。
     * <p>
     * 先校验 ID 是否存在，然后将前端传入的 ID 设置到实体上执行更新。
     * 只有非 null 的字段会被更新（由 MyBatis-Plus 默认策略决定）。
     * </p>
     *
     * @param id     要更新的团长主键 ID
     * @param leader 包含更新字段的团长实体
     * @return 更新后的团长实体
     * @throws BusinessException 如果团长不存在
     */
    public Leader update(Long id, Leader leader) {
        getById(id);
        validateRequired(leader);
        leader.setId(id);
        leaderMapper.updateById(leader);
        return leader;
    }

    /**
     * 删除团长。
     * <p>
     * 先校验 ID 是否存在，然后执行物理删除。
     * </p>
     *
     * @param id 要删除的团长主键 ID
     * @throws BusinessException 如果团长不存在
     */
    public void delete(Long id) {
        getById(id);
        leaderMapper.deleteById(id);
    }

    /**
     * 批量删除团长。
     *
     * @param ids 要删除的团长 ID 列表
     * @return 删除的条数
     * @throws BusinessException 如果 ID 列表为空
     */
    @Transactional
    public int batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("请选择要删除的团长");
        }
        return leaderMapper.deleteBatchIds(ids);
    }

    /**
     * 校验团长必填字段：姓名、电话、配送方式均不能为空。
     *
     * @param leader 团长实体
     * @throws BusinessException 如果任一必填字段为空
     */
    private void validateRequired(Leader leader) {
        if (leader.getName() == null || leader.getName().trim().isEmpty()) {
            throw new BusinessException("团长姓名不能为空");
        }
        if (leader.getPhone() == null || leader.getPhone().trim().isEmpty()) {
            throw new BusinessException("联系电话不能为空");
        }
        if (leader.getDeliveryType() == null || leader.getDeliveryType().trim().isEmpty()) {
            throw new BusinessException("请选择配送方式");
        }
    }

    /**
     * 从 Excel 文件批量导入团长信息。
     * <p>
     * 导入策略：以团长姓名为唯一标识（name 字段），如果数据库中已存在同名团长，
     * 则更新该记录；否则新增一条记录。这种"存在则更新，不存在则新增"的策略称为 upsert。
     * </p>
     *
     * <h3>Excel 列映射规则（第 0 列开始）：</h3>
     * <ol>
     *   <li>列 0：团长姓名（必填，跳过空行）</li>
     *   <li>列 1：微信名</li>
     *   <li>列 2：微信号</li>
     *   <li>列 3：联系电话</li>
     *   <li>列 4：地址</li>
     *   <li>列 5：省</li>
     *   <li>列 6：市</li>
     *   <li>列 7：区</li>
     *   <li>列 8：配送方式</li>
     *   <li>列 9：配送费（数值类型）</li>
     * </ol>
     *
     * @param file 前端上传的 MultipartFile（Excel .xlsx 文件）
     * @return 成功导入的记录条数
     * @throws BusinessException 如果 Excel 解析失败
     */
    @Transactional
    public int importFromExcel(MultipartFile file) {
        // 使用 try-with-resources 自动关闭 InputStream 和 Workbook，防止资源泄漏
        try (InputStream is = file.getInputStream(); Workbook workbook = new XSSFWorkbook(is)) {
            // 获取第一个工作表
            Sheet sheet = workbook.getSheetAt(0);
            int count = 0;
            // 从第 1 行开始遍历（第 0 行是表头，跳过）
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                // 跳过空白行（整行为 null）
                if (row == null) continue;
                // 读取第 0 列：团长姓名（必填项，为空则跳过该行）
                String name = getCellString(row, 0);
                if (name.isEmpty()) continue;
                // 读取必填列：电话（列3）、配送方式（列8）
                String phone = getCellString(row, 3);
                if (phone.isEmpty()) throw new BusinessException("第" + (i + 1) + "行：联系电话不能为空");
                String deliveryType = getCellString(row, 8);
                if (deliveryType.isEmpty()) throw new BusinessException("第" + (i + 1) + "行：配送方式不能为空");
                // 校验配送方式是否在字典表中存在
                Long dictCount = sysDictMapper.selectCount(
                        new LambdaQueryWrapper<SysDict>()
                                .eq(SysDict::getDictType, "delivery_type")
                                .eq(SysDict::getDictValue, deliveryType));
                if (dictCount == 0) throw new BusinessException("第" + (i + 1) + "行：配送方式「" + deliveryType + "」不在字典表中");
                // 构建团长实体，逐列读取 Excel 数据
                Leader leader = new Leader();
                leader.setName(name);
                leader.setWxName(getCellString(row, 1));
                leader.setWxId(getCellString(row, 2));
                leader.setPhone(phone);
                leader.setAddress(getCellString(row, 4));
                leader.setProvince(getCellString(row, 5));
                leader.setCity(getCellString(row, 6));
                leader.setDistrict(getCellString(row, 7));
                leader.setDeliveryType(deliveryType);
                leader.setDeliveryFee(getCellStringAsDouble(row, 9));
                // 按姓名查询是否已存在同名团长
                List<Leader> existing = leaderMapper.selectList(
                        new LambdaQueryWrapper<Leader>().eq(Leader::getName, name));
                if (!existing.isEmpty()) {
                    // 已存在：使用已有记录的 ID，执行更新操作
                    leader.setId(existing.get(0).getId());
                    leaderMapper.updateById(leader);
                } else {
                    // 不存在：执行新增插入
                    leaderMapper.insert(leader);
                }
                // 成功处理一行，计数器加 1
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
     * 将团长数据导出为 Excel 字节数组。
     * <p>
     * 支持按关键词（姓名）和配送方式过滤导出的范围。
     * 导出格式为 .xlsx，第一行为中文表头，后续行为数据行。
     * </p>
     *
     * <h3>导出列顺序：</h3>
     * <ol>
     *   <li>团长姓名</li>
     *   <li>微信名</li>
     *   <li>微信号</li>
     *   <li>联系电话</li>
     *   <li>地址</li>
     *   <li>省</li>
     *   <li>市</li>
     *   <li>区</li>
     *   <li>配送方式</li>
     *   <li>配送费</li>
     * </ol>
     *
     * @param keyword      搜索关键词，匹配团长姓名（可选）
     * @param deliveryType 配送方式过滤（可选）
     * @return Excel 文件的字节数组，可直接写入 HTTP 响应体
     * @throws BusinessException 如果 Excel 生成失败
     */
    public byte[] exportToExcel(String keyword, String deliveryType) {
        // 第一步：构建查询条件，与分页查询逻辑一致
        LambdaQueryWrapper<Leader> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Leader::getName, keyword);
        }
        if (deliveryType != null && !deliveryType.isEmpty()) {
            wrapper.eq(Leader::getDeliveryType, deliveryType);
        }
        wrapper.orderByDesc(Leader::getUpdatedAt);
        // 执行查询，获取所有符合条件的团长（不分页，全部导出）
        List<Leader> leaders = leaderMapper.selectList(wrapper);

        // 第二步：创建 Excel 工作簿并写入数据
        // 使用 try-with-resources 确保 Workbook 和 ByteArrayOutputStream 自动关闭
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            // 创建工作表，名称为"团长信息"
            Sheet sheet = workbook.createSheet("团长信息");
            // 创建表头行（第 0 行）
            Row header = sheet.createRow(0);
            String[] headers = {"团长姓名", "微信名", "微信号", "联系电话", "地址", "省", "市", "区", "配送方式", "配送费"};
            // 填充表头各列
            for (int i = 0; i < headers.length; i++) {
                header.createCell(i).setCellValue(headers[i]);
            }

            // 为配送方式列（第8列，0-indexed）添加下拉数据校验，限定只能选择字典表中的配送方式
            List<String> deliveryTypes = sysDictMapper.selectList(
                    new LambdaQueryWrapper<SysDict>()
                            .eq(SysDict::getDictType, "delivery_type")
                            .eq(SysDict::getStatus, 1)
                            .orderByAsc(SysDict::getSortOrder)
            ).stream().map(SysDict::getDictValue).collect(Collectors.toList());
            if (!deliveryTypes.isEmpty()) {
                DataValidationHelper dvHelper = sheet.getDataValidationHelper();
                DataValidationConstraint constraint = dvHelper.createExplicitListConstraint(
                        deliveryTypes.toArray(new String[0]));
                // 应用到第8列（配送方式），覆盖第1行到第5000行数据区域
                CellRangeAddressList addressList = new CellRangeAddressList(1, 5000, 8, 8);
                DataValidation validation = dvHelper.createValidation(constraint, addressList);
                validation.setShowErrorBox(true);
                validation.createErrorBox("输入错误", "请从下拉列表中选择配送方式");
                sheet.addValidationData(validation);
            }

            // 填充数据行，从第 1 行开始
            for (int i = 0; i < leaders.size(); i++) {
                Leader l = leaders.get(i);
                Row row = sheet.createRow(i + 1);
                // 逐列写入，对 null 值做保护，输出空字符串避免 NPE
                row.createCell(0).setCellValue(l.getName() != null ? l.getName() : "");
                row.createCell(1).setCellValue(l.getWxName() != null ? l.getWxName() : "");
                row.createCell(2).setCellValue(l.getWxId() != null ? l.getWxId() : "");
                row.createCell(3).setCellValue(l.getPhone() != null ? l.getPhone() : "");
                row.createCell(4).setCellValue(l.getAddress() != null ? l.getAddress() : "");
                row.createCell(5).setCellValue(l.getProvince() != null ? l.getProvince() : "");
                row.createCell(6).setCellValue(l.getCity() != null ? l.getCity() : "");
                row.createCell(7).setCellValue(l.getDistrict() != null ? l.getDistrict() : "");
                row.createCell(8).setCellValue(l.getDeliveryType() != null ? l.getDeliveryType() : "");
                // 配送费为数值类型，单独处理
                Cell feeCell = row.createCell(9);
                feeCell.setCellValue(l.getDeliveryFee() != null ? l.getDeliveryFee().doubleValue() : 0);
            }
            // 第三步：将工作簿内容写入字节数组输出流
            workbook.write(os);
            // 返回字节数组，由 Controller 写入 HTTP 响应
            return os.toByteArray();
        } catch (Exception e) {
            throw new BusinessException("导出Excel失败: " + e.getMessage());
        }
    }

    /**
     * 从 Excel 单元格读取数值类型，转换为 BigDecimal。
     * <p>
     * 该方法会尝试处理两种单元格类型：
     * </p>
     * <ul>
     *   <li>NUMERIC：直接读取数值，转换为 BigDecimal</li>
     *   <li>STRING：将字符串解析为 BigDecimal</li>
     *   <li>其他类型或解析失败：返回 BigDecimal.ZERO</li>
     * </ul>
     *
     * @param row 当前行对象
     * @param col 列索引（从 0 开始）
     * @return 单元格对应的 BigDecimal 值，空值/非法值返回 BigDecimal.ZERO
     */
    private BigDecimal getCellStringAsDouble(Row row, int col) {
        Cell cell = row.getCell(col);
        // 单元格为 null 直接返回 0
        if (cell == null) return BigDecimal.ZERO;
        try {
            // 根据单元格类型分别处理
            return switch (cell.getCellType()) {
                case NUMERIC -> BigDecimal.valueOf(cell.getNumericCellValue());
                case STRING -> {
                    String s = cell.getStringCellValue().trim();
                    // 空字符串返回 0，否则解析为 BigDecimal
                    yield s.isEmpty() ? BigDecimal.ZERO : new BigDecimal(s);
                }
                default -> BigDecimal.ZERO;
            };
        } catch (Exception e) {
            // 任何解析异常都返回 0，保证导入不会因个别单元格格式问题而中断
            return BigDecimal.ZERO;
        }
    }

    /**
     * 从 Excel 单元格读取字符串值。
     * <p>
     * 处理两种常见的单元格类型：
     * </p>
     * <ul>
     *   <li>STRING：去除首尾空格后返回</li>
     *   <li>NUMERIC：将数值转为整数字符串（如 13800138000 不会被转成科学计数法）</li>
     *   <li>其他类型或单元格为 null：返回空字符串</li>
     * </ul>
     *
     * @param row 当前行对象
     * @param col 列索引（从 0 开始）
     * @return 单元格字符串值，null 返回空字符串
     */
    private String getCellString(Row row, int col) {
        Cell cell = row.getCell(col);
        // 单元格不存在时返回空字符串
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            // 字符串类型：去除首尾空格
            case STRING -> cell.getStringCellValue().trim();
            // 数值类型：转为长整型再转字符串（避免科学计数法，保留整数精度）
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            // 其他类型（布尔、空白等）统一返回空字符串
            default -> "";
        };
    }
}
