package com.huiwei.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 配置类 —— 实现 {@link WebMvcConfigurer} 接口，预留自定义 MVC 配置入口。
 *
 * <p>当前为空实现，用于未来扩展需求，例如：
 * <ul>
 *   <li>添加自定义拦截器（Interceptor）</li>
 *   <li>配置跨域资源共享（CORS）的全局规则</li>
 *   <li>注册自定义参数解析器（ArgumentResolver）或返回值处理器（ReturnValueHandler）</li>
 *   <li>配置静态资源映射和缓存策略</li>
 * </ul>
 *
 * <p>{@code @Configuration} 确保此类被 Spring 容器管理，并能在应用启动时加载 MVC 相关配置。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
}
