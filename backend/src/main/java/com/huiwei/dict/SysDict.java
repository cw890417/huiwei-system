package com.huiwei.dict;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 系统字典实体类。
 * <p>
 * 映射到数据库的 <code>sys_dict</code> 表，用于存储可配置的码值信息。
 * 前端下拉框、单选等组件的选项数据应从本表读取，避免硬编码。
 * </p>
 *
 * <p>典型用法：
 * <pre>{@code
 *   GET /api/v1/dict/list?type=delivery_type
 *   // 返回 [{"dictLabel":"城配","dictValue":"城配"}, ...]
 * }</pre>
 * </p>
 */
@Data
@TableName("sys_dict")
public class SysDict {

    /**
     * 主键 ID，数据库自增。
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 字典类型（如 delivery_type、order_status 等），用于分组筛选。
     */
    private String dictType;

    /**
     * 字典标签，前端展示的中文名称。
     */
    private String dictLabel;

    /**
     * 字典值，实际存储/传输的值（通常与 label 相同，也可不同）。
     */
    private String dictValue;

    /**
     * 排序序号，数值越小越靠前。
     */
    private Integer sortOrder;

    /**
     * 状态：1 启用，0 禁用。
     */
    private Integer status;

    /**
     * 创建时间，由 MyBatis-Plus 自动填充。
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间，由 MyBatis-Plus 自动填充。
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
