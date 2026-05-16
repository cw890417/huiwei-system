package com.huiwei.role;

import com.huiwei.common.dto.ApiResponse;
import com.huiwei.menu.MenuService;
import com.huiwei.role.dto.RoleSaveRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 角色管理 REST 控制器 —— 提供角色和权限的 CRUD API。
 *
 * <p>接口路径前缀：{@code /api/v1/roles}
 *
 * <p>接口说明：
 * <ul>
 *   <li>{@code GET /} —— 查询当前租户下所有角色</li>
 *   <li>{@code GET /{id}} —— 查询单个角色详情（含权限列表和全量菜单树）</li>
 *   <li>{@code POST /} —— 创建角色并分配权限</li>
 *   <li>{@code PUT /{id}} —— 更新角色信息及权限</li>
 *   <li>{@code DELETE /{id}} —— 删除角色及其权限</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1/roles")
public class RoleController {

    private final RoleService roleService;
    private final MenuService menuService;

    public RoleController(RoleService roleService, MenuService menuService) {
        this.roleService = roleService;
        this.menuService = menuService;
    }

    /**
     * 查询当前租户下的所有角色。
     *
     * @return 角色列表
     */
    @GetMapping
    public ApiResponse<List<Role>> list() {
        return ApiResponse.success(roleService.listByTenant());
    }

    /**
     * 查询角色详情，包含角色基本信息、模块权限列表和全量菜单树。
     *
     * @param id 角色ID
     * @return 包含 role（角色信息）、permissions（权限列表）、menus（全量菜单树）的 Map
     */
    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> get(@PathVariable Long id) {
        Role role = roleService.getById(id);
        List<RolePermission> perms = roleService.getPermissions(id);
        Map<String, Object> result = new HashMap<>();
        result.put("role", role);
        result.put("permissions", perms);
        result.put("menus", menuService.getFullMenuTree());
        return ApiResponse.success(result);
    }

    /**
     * 创建角色并分配模块权限。
     *
     * @param req 包含角色名称、描述和权限列表的请求
     * @return 创建成功的角色实体
     */
    @PostMapping
    public ApiResponse<Role> create(@Valid @RequestBody RoleSaveRequest req) {
        return ApiResponse.success(roleService.create(req));
    }

    /**
     * 更新角色信息及权限（全量替换权限列表）。
     *
     * @param id  角色ID
     * @param req 更新后的角色信息
     * @return 更新后的角色实体
     */
    @PutMapping("/{id}")
    public ApiResponse<Role> update(@PathVariable Long id, @Valid @RequestBody RoleSaveRequest req) {
        return ApiResponse.success(roleService.update(id, req));
    }

    /**
     * 删除角色及其关联权限。
     * 如果角色下还有用户则返回错误。
     *
     * @param id 角色ID
     * @return 空响应表示成功
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return ApiResponse.success();
    }
}
