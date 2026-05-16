package com.huiwei.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户实体类 —— 映射到数据库 {@code users} 表。
 *
 * <p>字段说明：
 * <ul>
 *   <li>{@code id} —— 主键，自增（AUTO）</li>
 *   <li>{@code tenantId} —— 所属公司ID，平台管理员为NULL</li>
 *   <li>{@code roleId} —— 角色ID</li>
 *   <li>{@code expiredAt} —— 个人到期时间，NULL表示永不过期</li>
 *   <li>{@code username} —— 用户名，用于登录</li>
 *   <li>{@code passwordHash} —— BCrypt 加密后的密码哈希值</li>
 *   <li>{@code realName} —— 用户真实姓名，前端展示用</li>
 *   <li>{@code role} —— 角色标识（如 ADMIN、OPERATOR）</li>
 *   <li>{@code status} —— 账号状态：1=启用，0=禁用，null=未设置</li>
 *   <li>{@code createdAt} —— 创建时间，插入时自动填充</li>
 *   <li>{@code updatedAt} —— 更新时间，插入和更新时自动填充</li>
 * </ul>
 *
 * <p>时间字段的自动填充由 {@link com.huiwei.common.config.MyMetaObjectHandler} 完成。
 */
@Data
@TableName("users")
public class User {

    /** 主键ID，自增策略 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属公司ID，平台管理员为NULL */
    private Long tenantId;

    /** 角色ID */
    private Long roleId;

    /** 个人到期时间，NULL表示永不过期 */
    private LocalDateTime expiredAt;

    /** 用户名，用于登录的唯一标识 */
    private String username;

    /** BCrypt 加密后的密码哈希值 */
    private String passwordHash;

    /** 用户真实姓名 */
    private String realName;

    /** 角色标识（如 ADMIN、OPERATOR、VIEWER） */
    private String role;

    /** 账号状态：1=启用，0=禁用 */
    private Integer status;

    /** 创建时间，仅在插入时由 MyMetaObjectHandler 自动填充 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间，插入和更新时均由 MyMetaObjectHandler 自动填充 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
