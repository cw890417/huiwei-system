package com.huiwei.product;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品实体类。
 * <p>
 * 映射到数据库的 <code>products</code> 表，存储商品的完整信息，
 * 包括编码、名称、规格、分类、单位、换算系数、价格等业务字段。
 * </p>
 */
@Data
@TableName("products")
public class Product {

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
     * 商品编码（SKU 编码），用于唯一标识一个商品。
     */
    private String code;

    /**
     * 商品名称。
     */
    private String name;

    /**
     * 商品规格描述（如：500g/袋）。
     */
    private String spec;

    /**
     * 所属分类 ID，关联 categories 表。
     */
    private Long categoryId;

    /**
     * 分类名称（非数据库字段，查询时从 categories 表关联填充）。
     */
    @TableField(exist = false)
    private String categoryName;

    /**
     * 计量单位（如：斤、个、瓶）。
     */
    private String unit;

    /**
     * 换算系数，用于基础单位与实际库存单位之间的换算。
     */
    private BigDecimal convertFactor;

    /**
     * 体积系数，用于物流体积计算。
     */
    private BigDecimal volumeFactor;

    /**
     * 成本价，单位为元。
     */
    private BigDecimal costPrice;

    /**
     * 销售价格，单位为元。
     */
    private BigDecimal price;

    /**
     * 商品状态（如：0-下架，1-上架）。
     */
    private Integer status;

    /**
     * 创建时间，由 MyBatis-Plus 自动填充（插入时）。
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间，由 MyBatis-Plus 自动填充（插入和更新时）。
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
