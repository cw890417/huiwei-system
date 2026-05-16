package com.huiwei.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户保存请求 DTO —— 用于创建和更新用户。
 *
 * <p>创建时用户名、姓名、密码为必填；更新时密码可选（不填则不修改密码）。
 * 平台管理员可以通过 {@code tenantId} 字段为用户指定所属公司。
 */
@Data
public class UserSaveRequest {

    /** 用户名（登录账号），必填 */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /** 密码，创建时必填，更新时可选（不填则不修改密码） */
    private String password;

    /** 真实姓名，必填 */
    @NotBlank(message = "姓名不能为空")
    private String realName;

    /** 所属公司ID，平台管理员创建用户时可指定 */
    private Long tenantId;

    /** 角色标识（如 tenant_admin、viewer） */
    private String role;

    /** 关联的角色ID */
    private Long roleId;

    /** 账号状态：1=启用，0=禁用 */
    private Integer status;

    /** 个人到期时间，NULL 表示永不过期 */
    private LocalDateTime expiredAt;
}
