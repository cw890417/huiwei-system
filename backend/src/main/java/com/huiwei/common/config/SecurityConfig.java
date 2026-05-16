package com.huiwei.common.config;

import com.huiwei.common.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Spring Security 安全配置类 —— 定义认证、授权、CORS、密码编码等安全策略。
 *
 * <p>安全架构设计：
 * <ul>
 *   <li><b>无状态会话</b>：使用 {@code SessionCreationPolicy.STATELESS}，不创建 HTTP Session，
 *       每次请求都通过 JWT Token 进行身份验证</li>
 *   <li><b>JWT 过滤器</b>：自定义 {@link JwtAuthenticationFilter} 在
 *       {@link UsernamePasswordAuthenticationFilter} 之前执行，从请求头提取并验证 Token</li>
 *   <li><b>CSRF 禁用</b>：前后端分离 + JWT 无状态架构中无需 CSRF 防护</li>
 *   <li><b>CORS 全放通</b>：允许所有来源、所有方法、所有请求头，适合开发阶段</li>
 *   <li><b>路径白名单</b>：登录接口、错误页面、Knife4j 文档接口无需认证</li>
 * </ul>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    /**
     * 构造函数注入 JWT 认证过滤器。
     *
     * @param jwtFilter JWT 认证过滤器实例
     */
    public SecurityConfig(JwtAuthenticationFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    /**
     * 配置安全过滤器链 —— Spring Security 的核心配置。
     *
     * <p>配置顺序说明：
     * <ol>
     *   <li>CORS 配置</li>
     *   <li>禁用 CSRF（前后端分离 + JWT 场景不需要）</li>
     *   <li>设置为无状态会话（STATELESS）</li>
     *   <li>配置请求授权规则</li>
     *   <li>在 UsernamePasswordAuthenticationFilter 之前插入 JWT 过滤器</li>
     * </ol>
     *
     * @param http HttpSecurity 配置对象
     * @return 构建好的 SecurityFilterChain Bean
     * @throws Exception 配置异常
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 配置跨域资源共享（CORS）
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            // 禁用 CSRF 防护（前后端分离 + JWT 无状态会话，不需要 CSRF）
            .csrf(csrf -> csrf.disable())
            // 设置为无状态会话，不创建 HttpSession
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // 配置 URL 路径的权限规则
            .authorizeHttpRequests(auth -> auth
                // 登录接口：允许匿名访问
                .requestMatchers("/api/v1/auth/login").permitAll()
                // Spring Boot 默认错误页面：允许匿名访问
                .requestMatchers("/error").permitAll()
                // Knife4j API 文档页面和静态资源：允许匿名访问
                .requestMatchers("/doc.html", "/webjars/**", "/v3/api-docs/**").permitAll()
                // 其余所有请求都需要认证
                .anyRequest().authenticated()
            )
            // 在 Spring Security 默认的表单登录过滤器之前插入 JWT 认证过滤器
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /**
     * 密码编码器 Bean —— 使用 BCrypt 算法。
     *
     * <p>BCrypt 是一种自适应哈希算法，内置盐值（salt），能有效抵抗彩虹表攻击。
     * Spring Security 推荐使用 BCrypt 作为密码存储方案。
     *
     * @return BCryptPasswordEncoder 实例
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * CORS 配置源 Bean —— 定义跨域请求的允许规则。
     *
     * <p>当前配置适用于开发环境，允许：
     * <ul>
     *   <li>所有来源域名（通过 {@code setAllowedOriginPatterns}）</li>
     *   <li>常用 HTTP 方法：GET、POST、PUT、DELETE、OPTIONS</li>
     *   <li>所有请求头</li>
     *   <li>携带 Cookie / Authorization 等凭证信息</li>
     * </ul>
     *
     * <p><b>注意</b>：生产环境应限制允许的来源域名，避免安全隐患。
     *
     * @return CorsConfigurationSource 实例
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        // 允许所有来源域名模式
        config.setAllowedOriginPatterns(List.of("*"));
        // 允许常用的 RESTful HTTP 方法
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // 允许所有请求头
        config.setAllowedHeaders(List.of("*"));
        // 允许携带凭证（Cookie、Authorization 头等）
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 对所有路径注册 CORS 配置
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
