package com.huiwei.common.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.huiwei.common.entity.User;
import com.huiwei.common.mapper.UserMapper;
import com.huiwei.role.RolePermission;
import com.huiwei.role.RolePermissionMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.List;

/**
 * 权限拦截器 —— 在 Controller 方法执行前校验用户是否拥有访问当前模块的权限。
 *
 * <p>拦截所有 {@code /api/v1/**} 请求（排除 {@code /api/v1/auth/**}）：
 * <ol>
 *   <li>根据请求URI解析对应的业务模块</li>
 *   <li>管理类接口（tenants/users/roles）跳过权限检查，由各自Service/Controller控制</li>
 *   <li>admin 角色拥有所有模块的完整权限，无需进一步检查</li>
 *   <li>其他用户根据其角色在 role_permissions 表中的配置判断权限</li>
 *   <li>GET/HEAD/OPTIONS 请求需要 r 或 rw 权限；POST/PUT/DELETE 请求需要 rw 权限</li>
 * </ol>
 */
@Component
public class PermissionInterceptor implements HandlerInterceptor {

    private final UserMapper userMapper;
    private final RolePermissionMapper rolePermissionMapper;

    /**
     * 构造函数注入依赖。
     *
     * @param userMapper           用户数据访问层
     * @param rolePermissionMapper 角色权限数据访问层
     */
    public PermissionInterceptor(UserMapper userMapper, RolePermissionMapper rolePermissionMapper) {
        this.userMapper = userMapper;
        this.rolePermissionMapper = rolePermissionMapper;
    }

    /**
     * 在 Controller 方法执行前调用，进行权限校验。
     *
     * <p>返回 true 表示放行，false 或抛出异常表示拦截。
     *
     * @param request  HTTP请求对象
     * @param response HTTP响应对象
     * @param handler  处理器对象
     * @return true=放行，false=拦截
     * @throws Exception 权限不足时发送错误响应
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        // 1. 解析请求URI对应的模块
        String module = PermissionModule.resolveModule(request.getRequestURI());
        if (module == null) return true;

        String uri = request.getRequestURI();
        // 2. 管理类接口由各自的 Service/Controller 控制权限，跳过拦截
        if (uri.startsWith("/api/v1/tenants") || uri.startsWith("/api/v1/users")
                || uri.startsWith("/api/v1/roles")) return true;

        // 3. 获取当前登录用户名
        String username = request.getUserPrincipal() != null ? request.getUserPrincipal().getName() : null;
        if (username == null) {
            response.sendError(401, "未认证");
            return false;
        }

        // 4. 查询用户信息
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        // admin 角色拥有全部权限
        if (user != null && "admin".equals(user.getRole())) return true;

        // 5. 非admin用户必须分配了角色
        if (user == null || user.getRoleId() == null) {
            response.sendError(403, "未分配角色");
            return false;
        }

        // 6. 查询用户的角色权限配置
        List<RolePermission> perms = rolePermissionMapper.selectList(
                new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, user.getRoleId()));
        String permLevel = perms.stream()
                .filter(p -> p.getModule().equals(module))
                .map(RolePermission::getPermLevel)
                .findFirst().orElse(null);

        // 7. 无该模块的任何权限
        if (permLevel == null) {
            response.sendError(403, "无权限访问该模块");
            return false;
        }

        // 8. 根据请求方法判断读/写权限
        String method = request.getMethod();
        if ("GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method)
                || "OPTIONS".equalsIgnoreCase(method)) {
            // 读请求：需要 r 或 rw 权限
            if (!"r".equals(permLevel) && !"rw".equals(permLevel)) {
                response.sendError(403, "无权限访问该模块");
                return false;
            }
        } else {
            // 写请求：需要 rw 权限
            if (!"rw".equals(permLevel)) {
                response.sendError(403, "该模块仅支持只读访问");
                return false;
            }
        }
        return true;
    }
}
