package com.huiwei.leader;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 团长实体类。
 * <p>
 * 映射到数据库的 <code>leaders</code> 表，存储社区团长的基本信息，
 * 包括姓名、微信、联系方式、收货地址、配送方式及配送费等。
 * 使用 MyBatis-Plus 注解进行表映射和主键策略配置。
 * </p>
 */
@Data
@TableName("leaders")
public class Leader {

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
     * 团长真实姓名。
     */
    private String name;

    /**
     * 微信昵称。
     */
    private String wxName;

    /**
     * 微信号。
     */
    private String wxId;

    /**
     * 联系电话。
     */
    private String phone;

    /**
     * 详细收货地址。
     */
    private String address;

    /**
     * 所在省份。
     */
    private String province;

    /**
     * 所在城市。
     */
    private String city;

    /**
     * 所在区县。
     */
    private String district;

    /**
     * 配送方式（如：自提、送货上门等）。
     */
    private String deliveryType;

    /**
     * 经度坐标，用于地图定位。
     */
    private BigDecimal lng;

    /**
     * 纬度坐标，用于地图定位。
     */
    private BigDecimal lat;

    /**
     * 配送费用，单位为元。
     */
    private BigDecimal deliveryFee;

    /**
     * 状态（如：0-禁用，1-正常）。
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
