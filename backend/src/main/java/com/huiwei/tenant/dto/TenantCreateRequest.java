package com.huiwei.tenant.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 租户创建请求 DTO —— 包含公司基本信息和初始管理员信息。
 *
 * <p>创建租户时会同时创建一个默认管理员角色和一个管理员用户账号，
 * 因此请求中需要包含管理员相关信息。
 */
@Data
public class TenantCreateRequest {

    /** 公司名称，必填 */
    @NotBlank(message = "公司名称不能为空")
    private String name;

    /** 联系人姓名 */
    private String contactName;

    /** 联系人电话 */
    private String contactPhone;

    /** 公司到期时间，NULL 表示永不过期 */
    private LocalDateTime expiredAt;

    /** 管理员用户名，必填 */
    @NotBlank(message = "管理员用户名不能为空")
    private String adminUsername;

    /** 管理员密码，必填 */
    @NotBlank(message = "管理员密码不能为空")
    private String adminPassword;

    /** 管理员姓名，必填 */
    @NotBlank(message = "管理员姓名不能为空")
    private String adminRealName;
}
