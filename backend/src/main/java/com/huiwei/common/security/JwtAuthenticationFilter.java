package com.huiwei.common.security;

import com.huiwei.common.context.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * JWT 认证过滤器 —— 在每个 HTTP 请求到达 Controller 之前，从请求头中提取并验证 JWT Token。
 *
 * <p>继承 {@link OncePerRequestFilter} 确保每个请求只执行一次过滤逻辑。
 * 在 {@link com.huiwei.common.config.SecurityConfig} 中注册到
 * {@link org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter} 之前。
 *
 * <p>认证流程：
 * <ol>
 *   <li>从请求头 {@code Authorization: Bearer <token>} 中提取 Token</li>
 *   <li>验证 Token 的有效性（签名、过期时间等）</li>
 *   <li>如果有效，解析 Token 中的用户信息并设置到 Spring Security 安全上下文中</li>
 *   <li>无论 Token 是否有效，都继续执行后续过滤器链</li>
 * </ol>
 *
 * <p>不会拦截未携带 Token 的请求——这些请求将交给后续的安全机制处理（如返回 401 或 403）。
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;

    /**
     * 构造函数注入 JWT Token 处理工具。
     *
     * @param jwtTokenProvider JWT Token 的生成与验证工具
     */
    public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    /**
     * 执行过滤逻辑 —— 对每个 HTTP 请求进行 JWT 身份认证。
     *
     * <p>核心步骤：
     * <ol>
     *   <li>调用 {@link #extractToken(HttpServletRequest)} 提取 Bearer Token</li>
     *   <li>如果 Token 存在且验证通过，则解析 Token 获取用户身份</li>
     *   <li>构建 {@link UsernamePasswordAuthenticationToken} 并设置到安全上下文</li>
     *   <li>调用 {@code filterChain.doFilter()} 继续过滤器链</li>
     * </ol>
     *
     * @param request     HTTP 请求对象
     * @param response    HTTP 响应对象
     * @param filterChain 过滤器链，处理完毕后必须调用 doFilter 将请求传递下去
     * @throws ServletException Servlet 异常
     * @throws IOException      IO 异常
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // 1. 从请求头中提取 JWT Token
        String token = extractToken(request);
        // 2. Token 存在且有效时，解析并设置认证信息到安全上下文
        if (token != null && jwtTokenProvider.validateToken(token)) {
            var claims = jwtTokenProvider.parseToken(token);
            // 3. 提取 tenantId，设置到 ThreadLocal，供 MyBatis-Plus 租户插件使用
            Object tid = claims.get("tenantId");
            if (tid != null) {
                TenantContext.set(((Number) tid).longValue());
            }
            // 4. 构建认证令牌：主体为用户名，密码为空，权限列表暂时为空
            var auth = new UsernamePasswordAuthenticationToken(
                    claims.getSubject(), null, Collections.emptyList());
            // 5. 将认证信息存入 Spring Security 上下文，后续 Controller 可通过 Principal 获取
            SecurityContextHolder.getContext().setAuthentication(auth);
        }
        try {
            // 6. 继续执行后续过滤器链
            filterChain.doFilter(request, response);
        } finally {
            // 7. 请求结束后清除 ThreadLocal，防止内存泄漏
            TenantContext.clear();
        }
    }

    /**
     * 从 HTTP 请求头中提取 Bearer Token。
     *
     * <p>解析规则：
     * <ul>
     *   <li>请求头名称为 {@code Authorization}</li>
     *   <li>值格式为 {@code Bearer <token>}，其中 "Bearer " 占 7 个字符</li>
     *   <li>不符合格式或值为空时返回 null</li>
     * </ul>
     *
     * @param request HTTP 请求对象
     * @return 提取到的 Token 字符串，格式不正确时返回 null
     */
    private String extractToken(HttpServletRequest request) {
        // 获取 Authorization 请求头
        String bearer = request.getHeader("Authorization");
        // 检查是否非空且以 "Bearer " 开头
        if (StringUtils.hasText(bearer) && bearer.startsWith("Bearer ")) {
            // 去掉 "Bearer " 前缀，返回纯 Token 字符串
            return bearer.substring(7);
        }
        return null;
    }
}
