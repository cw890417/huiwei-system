package com.huiwei.tenant;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 公司/租户实体类 —— 映射到数据库 {@code tenants} 表。
 *
 * <p>字段说明：
 * <ul>
 *   <li>{@code id} —— 主键，自增（AUTO）</li>
 *   <li>{@code name} —— 公司名称</li>
 *   <li>{@code contactName} —— 联系人姓名</li>
 *   <li>{@code contactPhone} —— 联系人电话</li>
 *   <li>{@code expiredAt} —— 公司到期时间，NULL表示永不过期</li>
 *   <li>{@code status} —— 公司状态：1=启用，0=禁用</li>
 *   <li>{@code createdAt} —— 创建时间，插入时自动填充</li>
 *   <li>{@code updatedAt} —— 更新时间，插入和更新时自动填充</li>
 * </ul>
 */
@Data
@TableName("tenants")
public class Tenant {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String contactName;
    private String contactPhone;
    private LocalDateTime expiredAt;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
