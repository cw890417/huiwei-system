package com.huiwei.common.config;

import com.huiwei.common.context.TenantContext;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;

import java.util.Set;

/**
 * MyBatis-Plus 多租户行级处理器 —— 实现 {@code TenantLineHandler} 接口，
 * 在 SQL 执行时自动为业务表添加租户过滤条件。
 *
 * <p>处理逻辑：
 * <ul>
 *   <li>从 {@link TenantContext} 获取当前请求的租户ID</li>
 *   <li>租户ID为 null 时不添加过滤条件（适用于平台管理员查询所有数据）</li>
 *   <li>自动拼接 {@code tenant_id = ?} 条件到 WHERE 子句</li>
 *   <li>管理类表（tenants、users、roles 等）不进行租户过滤</li>
 * </ul>
 *
 * <p>忽略租户过滤的表：
 * <ul>
 *   <li>tenants —— 租户表本身</li>
 *   <li>users —— 用户登录需跨租户查询</li>
 *   <li>roles / role_permissions —— 角色权限是平台级配置</li>
 *   <li>login_logs —— 登录日志需全局记录</li>
 *   <li>sys_dict —— 系统字典是平台级配置</li>
 *   <li>operation_logs —— 操作日志需全局记录</li>
 * </ul>
 */
public class TenantLineHandler implements com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler {

    /** 不需要进行租户过滤的管理类表 */
    private static final Set<String> IGNORE_TABLES = Set.of(
            "tenants", "users", "roles", "role_permissions", "login_logs",
            "sys_dict", "operation_logs"
    );

    /**
     * 获取当前请求的租户ID。
     *
     * @return 租户ID（LongValue），为 null 时不添加租户过滤条件
     */
    @Override
    public Expression getTenantId() {
        Long tenantId = TenantContext.get();
        if (tenantId == null) return null;
        return new LongValue(tenantId);
    }

    /** 租户ID对应的数据库列名 */
    @Override
    public String getTenantIdColumn() { return "tenant_id"; }

    /**
     * 判断是否需要忽略某个表的租户过滤。
     *
     * <p>当租户ID为 null 时（平台管理员），跳过所有表的租户过滤，允许跨租户查看数据。
     * 当租户ID非 null 时，只跳过管理类表。
     *
     * @param tableName 表名
     * @return true=跳过租户过滤，false=添加租户条件
     */
    @Override
    public boolean ignoreTable(String tableName) {
        // 平台管理员（租户ID为null）：跳过所有表的租户过滤，可跨公司查看数据
        if (TenantContext.get() == null) return true;
        return IGNORE_TABLES.contains(tableName);
    }
}
