package com.huiwei.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录请求 DTO —— 接收客户端提交的登录表单数据。
 *
 * <p>使用 Jakarta Bean Validation 确保字段不为空：
 * <ul>
 *   <li>{@code username} 用户名，不能为空</li>
 *   <li>{@code password} 密码，不能为空</li>
 * </ul>
 *
 * <p>{@code @Data} 是 Lombok 注解，自动生成 getter/setter/toString/equals/hashCode。
 */
@Data
public class LoginRequest {

    /** 用户名，不能为空 */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /** 密码，不能为空 */
    @NotBlank(message = "密码不能为空")
    private String password;
}
