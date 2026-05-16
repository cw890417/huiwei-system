package com.huiwei.product;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 商品分类实体类。
 * <p>
 * 映射到数据库的 <code>categories</code> 表，用于对商品进行归类管理。
 * 每个分类有名称和排序序号，用于控制前端展示顺序。
 * </p>
 */
@Data
@TableName("categories")
public class Category {

    /**
     * 主键 ID，数据库自增。
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 数据所属公司ID。
     */
    private Long tenantId;

    /**
     * 分类名称（如：蔬菜水果、肉禽蛋奶等）。
     */
    private String name;

    /**
     * 排序序号，数值越小排序越靠前。
     */
    private Integer sortOrder;

    /**
     * 创建时间，由 MyBatis-Plus 自动填充（插入时）。
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
