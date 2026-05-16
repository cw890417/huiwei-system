package com.huiwei.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 登录响应 DTO —— 登录成功后返回给客户端的数据。
 *
 * <p>包含三项信息：
 * <ul>
 *   <li>{@code token} —— JWT 令牌，客户端后续请求需携带此 Token</li>
 *   <li>{@code realName} —— 用户真实姓名，前端可用于显示</li>
 *   <li>{@code role} —— 用户角色（如 ADMIN/OPERATOR/VIEWER），前端用于权限控制</li>
 * </ul>
 *
 * <p>{@code @AllArgsConstructor} 生成全参构造函数，方便在 AuthService 中一行构造返回。
 */
@Data
@AllArgsConstructor
public class LoginResponse {

    /** JWT 访问令牌 */
    private String token;

    /** 用户真实姓名 */
    private String realName;

    /** 用户角色标识 */
    private String role;
}
