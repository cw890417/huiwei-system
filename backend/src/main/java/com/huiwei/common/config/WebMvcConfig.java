package com.huiwei.common.config;

import com.huiwei.common.security.PermissionInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 配置类 —— 注册权限拦截器等自定义 MVC 配置。
 *
 * <p>当前配置：
 * <ul>
 *   <li>注册 {@link PermissionInterceptor} 权限拦截器，拦截所有 {@code /api/v1/**} 请求，</li>
 *   <li>排除 {@code /api/v1/auth/**}（认证接口，无需权限检查）。</li>
 * </ul>
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final PermissionInterceptor permissionInterceptor;

    /**
     * 构造函数注入权限拦截器。
     *
     * @param permissionInterceptor 权限拦截器实例
     */
    public WebMvcConfig(PermissionInterceptor permissionInterceptor) {
        this.permissionInterceptor = permissionInterceptor;
    }

    /**
     * 注册拦截器到 Spring MVC 拦截器链。
     *
     * <p>拦截规则：
     * <ul>
     *   <li>匹配路径：{@code /api/v1/**} —— 所有API接口</li>
     *   <li>排除路径：{@code /api/v1/auth/**} —— 认证接口不需要权限检查</li>
     * </ul>
     *
     * @param registry 拦截器注册表
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(permissionInterceptor)
                .addPathPatterns("/api/v1/**")
                .excludePathPatterns("/api/v1/auth/**");
    }
}
