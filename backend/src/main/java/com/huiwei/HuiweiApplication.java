package com.huiwei;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.modulith.Modulithic;

/**
 * 慧维系统 Spring Boot 应用程序主入口。
 *
 * <p>职责：
 * <ul>
 *   <li>启动 Spring Boot 应用上下文</li>
 *   <li>启用 Spring Modulith 模块化架构支持，用于验证模块边界和依赖关系</li>
 * </ul>
 *
 * <p>{@code @Modulithic} 是 Spring Modulith 的核心注解，它会自动扫描
 * 应用程序的模块结构，并提供模块化验证、集成测试、文档生成等功能。
 */
@SpringBootApplication
@Modulithic
public class HuiweiApplication {

    /**
     * 应用程序启动入口。
     *
     * @param args 命令行参数，传递给 SpringApplication.run() 进行解析
     */
    public static void main(String[] args) {
        SpringApplication.run(HuiweiApplication.class, args);
    }
}
