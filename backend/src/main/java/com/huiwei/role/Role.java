package com.huiwei.role;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 角色实体类 —— 映射到数据库 {@code roles} 表。
 *
 * <p>字段说明：
 * <ul>
 *   <li>{@code id} —— 主键，自增</li>
 *   <li>{@code tenantId} —— 所属公司ID（平台级角色为NULL）</li>
 *   <li>{@code name} —— 角色名称</li>
 *   <li>{@code description} —— 角色描述</li>
 *   <li>{@code createdAt} —— 创建时间，自动填充</li>
 *   <li>{@code updatedAt} —— 更新时间，自动填充</li>
 * </ul>
 */
@Data
@TableName("roles")
public class Role {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private String name;
    private String description;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
