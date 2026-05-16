package com.huiwei.common.context;

/**
 * 租户上下文 —— 使用 ThreadLocal 存储当前请求对应的租户ID。
 *
 * <p>在整个请求处理过程中（从 JWT 过滤器解析 tenantId 到响应返回），
 * 通过 ThreadLocal 传递租户ID，供 MyBatis-Plus 多租户插件和业务逻辑使用。
 *
 * <p>使用方式：
 * <pre>{@code
 * // 设置（在 JWT 过滤器 doFilterInternal 中）
 * TenantContext.set(tenantId);
 * try {
 *     // 业务处理
 * } finally {
 *     // 清除（防止内存泄漏）
 *     TenantContext.clear();
 * }
 * }</pre>
 */
public class TenantContext {
    private static final ThreadLocal<Long> HOLDER = new ThreadLocal<>();

    /** 设置当前租户ID */
    public static void set(Long tenantId) { HOLDER.set(tenantId); }

    /** 获取当前租户ID，未设置时返回 null */
    public static Long get() { return HOLDER.get(); }

    /** 清除 ThreadLocal，防止内存泄漏 */
    public static void clear() { HOLDER.remove(); }
}
