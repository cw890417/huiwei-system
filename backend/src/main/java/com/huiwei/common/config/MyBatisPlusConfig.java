package com.huiwei.common.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 配置类 —— 注册核心插件。
 *
 * <p>当前配置：
 * <ul>
 *   <li>注册 {@link TenantLineInnerInterceptor} 多租户插件：自动为业务表 SQL 添加 {@code tenant_id = ?} 条件</li>
 *   <li>注册 {@link PaginationInnerInterceptor} 分页插件：指定数据库类型为 MySQL，
 *       在 Mapper 中使用 {@code Page<T>} 参数时自动生成分页 SQL</li>
 * </ul>
 *
 * <p>拦截器执行顺序：多租户插件 → 分页插件（先过滤再分页）。
 */
@Configuration
public class MyBatisPlusConfig {

    /**
     * 注册 MyBatis-Plus 拦截器 Bean。
     *
     * <p>核心要点：
     * <ol>
     *   <li>多租户插件：根据 {@link com.huiwei.common.context.TenantContext} 中的租户ID
     *       自动为业务表拼接 tenant_id 过滤条件</li>
     *   <li>分页插件：自动识别 {@code Page<T>} 参数并生成对应的 LIMIT 子句</li>
     * </ol>
     *
     * @return MybatisPlusInterceptor 实例，内部包含多租户和分页两个拦截器
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 添加多租户插件（在分页插件之前，确保先过滤租户数据再分页）
        interceptor.addInnerInterceptor(new TenantLineInnerInterceptor(new TenantLineHandler()));
        // 添加分页插件，指定数据库类型为 MySQL
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}
