package com.huiwei.common.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 配置类 —— 注册核心插件。
 *
 * <p>当前配置：
 * <ul>
 *   <li>注册 {@link PaginationInnerInterceptor} 分页插件，指定数据库类型为 MySQL。
 *       这样在 Mapper 中使用 {@code Page<T>} 参数时，MyBatis-Plus 会自动生成分页 SQL。</li>
 * </ul>
 *
 * <p>MybatisPlusInterceptor 是插件容器，内部可以添加多个 InnerInterceptor（如分页、乐观锁、多租户等）。
 */
@Configuration
public class MyBatisPlusConfig {

    /**
     * 注册 MyBatis-Plus 拦截器 Bean。
     *
     * <p>核心要点：添加了 MySQL 分页内部拦截器，
     * 使得 MyBatis-Plus 的 {@code Page<T>} 分页查询能够自动拼接 LIMIT 子句。
     *
     * @return MybatisPlusInterceptor 实例，内部包含分页拦截器
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 添加分页插件，指定数据库类型为 MySQL
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}
