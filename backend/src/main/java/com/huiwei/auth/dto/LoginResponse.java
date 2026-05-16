package com.huiwei.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录响应 DTO —— 登录成功后返回给客户端的数据。
 *
 * <p>包含三项信息：
 * <ul>
 *   <li>{@code token} —— JWT 令牌，客户端后续请求需携带此 Token</li>
 *   <li>{@code user} —— 用户详细信息（包含姓名、角色、公司ID等）</li>
 *   <li>{@code expiryWarning} —— 到期提醒消息，NULL表示未到期或永不到期</li>
 * </ul>
 *
 * <p>{@code @NoArgsConstructor} 用于 JSON 反序列化，{@code @AllArgsConstructor} 方便在 Service 中构造。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    /** JWT 访问令牌 */
    private String token;
    /** 用户信息 */
    private UserInfo user;
    /** 到期提醒（NULL表示未到期或永不到期） */
    private String expiryWarning;
}
