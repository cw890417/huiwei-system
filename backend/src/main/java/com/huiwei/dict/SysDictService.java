package com.huiwei.dict;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.huiwei.common.exception.BusinessException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * 系统字典业务服务。
 * <p>
 * 提供字典的 CRUD、批量删除、Excel 导入导出功能。
 * 通过数据库唯一索引 uk_type_value (dict_type, dict_value) 保障码值不重复，
 * 违反约束时抛出 BusinessException 给出友好提示。
 * </p>
 */
@Service
public class SysDictService {

    private final SysDictMapper sysDictMapper;

    /**
     * 构造器注入 SysDictMapper。
     */
    public SysDictService(SysDictMapper sysDictMapper) {
        this.sysDictMapper = sysDictMapper;
    }

    /**
     * 按字典类型查询启用的字典项列表（供前端下拉框等组件使用）。
     */
    public List<SysDict> listByType(String type) {
        return sysDictMapper.selectList(
                new LambdaQueryWrapper<SysDict>()
                        .eq(SysDict::getDictType, type)
                        .eq(SysDict::getStatus, 1)
                        .orderByAsc(SysDict::getSortOrder)
        );
    }

    /**
     * 查询所有字典项（不分页，供管理页面使用）。
     */
    public List<SysDict> listAll() {
        return sysDictMapper.selectList(
                new LambdaQueryWrapper<SysDict>()
                        .orderByAsc(SysDict::getDictType)
                        .orderByAsc(SysDict::getSortOrder)
        );
    }

    /**
     * 按 ID 查询单个字典项。
     */
    public SysDict getById(Long id) {
        SysDict dict = sysDictMapper.selectById(id);
        if (dict == null) {
            throw new BusinessException("字典项不存在");
        }
        return dict;
    }

    /**
     * 新增字典项。
     * <p>
     * 新增前先检查同一 dict_type + dict_value 是否已存在。
     * 数据库唯一索引 uk_type_value 作为兜底保障，即使程序检查漏过也会被数据库拦截。
     * </p>
     *
     * @throws BusinessException 如果同类型同值已存在，或数据库唯一约束冲突
     */
    public SysDict create(SysDict dict) {
        // 程序层重复检查（提前给出友好提示，避免走到数据库异常）
        checkDuplicate(dict.getDictType(), dict.getDictValue(), null);
        try {
            sysDictMapper.insert(dict);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("码值重复：类型[" + dict.getDictType() + "]下已存在值[" + dict.getDictValue() + "]");
        }
        return dict;
    }

    /**
     * 更新字典项。
     * <p>
     * 更新前先检查记录是否存在，再检查新的 dict_type + dict_value 组合是否与其他记录冲突。
     * </p>
     *
     * @throws BusinessException 记录不存在、或新类型+值与其他记录冲突、或数据库唯一约束冲突
     */
    public SysDict update(Long id, SysDict dict) {
        SysDict existing = sysDictMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("字典项不存在");
        }
        // 程序层重复检查（排除自身）
        String newType = dict.getDictType() != null ? dict.getDictType() : existing.getDictType();
        String newValue = dict.getDictValue() != null ? dict.getDictValue() : existing.getDictValue();
        checkDuplicate(newType, newValue, id);
        dict.setId(id);
        try {
            sysDictMapper.updateById(dict);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("码值重复：类型[" + newType + "]下已存在值[" + newValue + "]");
        }
        return sysDictMapper.selectById(id);
    }

    /**
     * 删除单个字典项。
     */
    public void delete(Long id) {
        SysDict existing = sysDictMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("字典项不存在");
        }
        sysDictMapper.deleteById(id);
    }

    /**
     * 批量删除字典项。
     *
     * @param ids 要删除的 ID 列表
     * @return 实际删除的条数
     */
    @Transactional
    public int batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("请选择要删除的码值");
        }
        return sysDictMapper.deleteBatchIds(ids);
    }

    /**
     * 从 Excel 文件批量导入字典项。
     * <p>
     * Excel 列映射（第 0 列开始）：
     * </p>
     * <ol>
     *   <li>列 0：dict_type（字典类型，必填）</li>
     *   <li>列 1：dict_label（字典标签，必填）</li>
     *   <li>列 2：dict_value（字典值，必填）</li>
     *   <li>列 3：sort_order（排序序号，选填，默认 0）</li>
     *   <li>列 4：status（状态，选填，默认 1）</li>
     * </ol>
     * <p>
     * 遇到重复码值时跳过该行并记录，不影响其他行的导入。
     * </p>
     *
     * @param file 前端上传的 Excel 文件
     * @return 导入结果信息（成功条数和跳过条数）
     */
    @Transactional
    public String importFromExcel(MultipartFile file) {
        try (InputStream is = file.getInputStream(); Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            int success = 0;
            List<String> skipped = new ArrayList<>();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String dictType = getCellString(row, 0);
                String dictLabel = getCellString(row, 1);
                String dictValue = getCellString(row, 2);
                // 必填字段为空则跳过
                if (dictType.isEmpty() || dictLabel.isEmpty() || dictValue.isEmpty()) continue;

                String sortOrderStr = getCellString(row, 3);
                int sortOrder = sortOrderStr.isEmpty() ? 0 : Integer.parseInt(sortOrderStr);
                String statusStr = getCellString(row, 4);
                int status = statusStr.isEmpty() ? 1 : Integer.parseInt(statusStr);

                // 检查是否已存在
                Long existingId = findExisting(dictType, dictValue);
                SysDict dict = new SysDict();
                dict.setDictType(dictType);
                dict.setDictLabel(dictLabel);
                dict.setDictValue(dictValue);
                dict.setSortOrder(sortOrder);
                dict.setStatus(status);

                try {
                    if (existingId != null) {
                        // 已存在则更新
                        dict.setId(existingId);
                        sysDictMapper.updateById(dict);
                    } else {
                        sysDictMapper.insert(dict);
                    }
                    success++;
                } catch (DuplicateKeyException e) {
                    skipped.add("第" + (i + 1) + "行: " + dictType + "/" + dictValue + " 重复");
                }
            }

            StringBuilder result = new StringBuilder("成功导入 " + success + " 条");
            if (!skipped.isEmpty()) {
                result.append("，跳过 ").append(skipped.size()).append(" 条重复");
            }
            return result.toString();
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("Excel解析失败: " + e.getMessage());
        }
    }

    /**
     * 导出所有字典项为 Excel 字节数组。
     * <p>
     * 导出列：dict_type, dict_label, dict_value, sort_order, status
     * </p>
     *
     * @return Excel 文件的字节数组
     */
    public byte[] exportToExcel() {
        List<SysDict> list = listAll();
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("码值信息");
            Row header = sheet.createRow(0);
            String[] headers = {"字典类型", "字典标签", "字典值", "排序序号", "状态"};
            for (int i = 0; i < headers.length; i++) {
                header.createCell(i).setCellValue(headers[i]);
            }
            for (int i = 0; i < list.size(); i++) {
                SysDict d = list.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(d.getDictType());
                row.createCell(1).setCellValue(d.getDictLabel());
                row.createCell(2).setCellValue(d.getDictValue());
                row.createCell(3).setCellValue(d.getSortOrder() != null ? d.getSortOrder() : 0);
                row.createCell(4).setCellValue(d.getStatus() != null ? d.getStatus() : 1);
            }
            workbook.write(os);
            return os.toByteArray();
        } catch (Exception e) {
            throw new BusinessException("Excel生成失败: " + e.getMessage());
        }
    }

    // ========== 内部辅助方法 ==========

    /**
     * 检查同一 dict_type + dict_value 是否已存在。
     *
     * @param type       字典类型
     * @param value      字典值
     * @param excludeId  排除的 ID（更新时排除自身），null 表示不排除
     * @throws BusinessException 如果同类型同值的记录已存在
     */
    private void checkDuplicate(String type, String value, Long excludeId) {
        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<SysDict>()
                .eq(SysDict::getDictType, type)
                .eq(SysDict::getDictValue, value);
        if (excludeId != null) {
            wrapper.ne(SysDict::getId, excludeId);
        }
        Long count = sysDictMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("码值重复：类型[" + type + "]下已存在值[" + value + "]");
        }
    }

    /**
     * 查找指定 dict_type + dict_value 的已有记录。
     *
     * @return 已有记录的 ID，不存在则返回 null
     */
    private Long findExisting(String dictType, String dictValue) {
        List<SysDict> list = sysDictMapper.selectList(
                new LambdaQueryWrapper<SysDict>()
                        .eq(SysDict::getDictType, dictType)
                        .eq(SysDict::getDictValue, dictValue)
        );
        return list.isEmpty() ? null : list.get(0).getId();
    }

    /**
     * 从 Excel 单元格读取字符串值。
     */
    private String getCellString(Row row, int col) {
        Cell cell = row.getCell(col);
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            default -> "";
        };
    }
}
