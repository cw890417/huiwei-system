package com.huiwei.menu;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.huiwei.common.entity.User;
import com.huiwei.common.mapper.UserMapper;
import com.huiwei.role.RolePermission;
import com.huiwei.role.RolePermissionMapper;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 菜单服务 —— 负责菜单树的构建和基于用户权限的过滤。
 *
 * <p>核心方法：
 * <ul>
 *   <li>{@link #getFullMenuTree()} —— 返回全量菜单树（角色配置页用）</li>
 *   <li>{@link #getUserMenuTree(String)} —— 返回当前用户可见的菜单树（侧边栏用）</li>
 * </ul>
 *
 * <p>过滤逻辑：
 * <ol>
 *   <li>admin 用户直接返回全量菜单树</li>
 *   <li>module != null 的菜单：用户必须有该模块的权限（r 或 rw）才保留</li>
 *   <li>module == null 的纯分组节点：检查是否有可见子节点，有则保留，无则剪掉</li>
 *   <li>visible = 0 的菜单始终不返回</li>
 *   <li>系统管理菜单（/users, /roles, /tenants）：admin 全部可见，tenant_admin 可见 /users 和 /roles，普通用户不可见</li>
 * </ol>
 */
@Service
public class MenuService {

    private final MenuMapper menuMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final UserMapper userMapper;

    public MenuService(MenuMapper menuMapper, RolePermissionMapper rolePermissionMapper, UserMapper userMapper) {
        this.menuMapper = menuMapper;
        this.rolePermissionMapper = rolePermissionMapper;
        this.userMapper = userMapper;
    }

    /**
     * 获取全量菜单树，包含所有 visible=1 的菜单项。
     *
     * @return 顶级菜单列表，每项包含子树
     */
    public List<Menu> getFullMenuTree() {
        List<Menu> allMenus = menuMapper.selectList(
                new LambdaQueryWrapper<Menu>()
                        .eq(Menu::getVisible, 1)
                        .orderByAsc(Menu::getSortOrder));
        return buildTree(allMenus);
    }

    /**
     * 获取当前用户可见的菜单树，根据角色权限过滤。
     *
     * @param username 当前登录用户名
     * @return 用户可见的顶级菜单列表，每项包含子树
     */
    public List<Menu> getUserMenuTree(String username) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));

        // admin 拥有全部菜单
        if (user != null && "admin".equals(user.getRole())) {
            return getFullMenuTree();
        }

        // 获取用户有权限的模块集合
        final Set<String> allowedModules;
        if (user != null && user.getRoleId() != null) {
            List<RolePermission> perms = rolePermissionMapper.selectList(
                    new LambdaQueryWrapper<RolePermission>()
                            .eq(RolePermission::getRoleId, user.getRoleId()));
            allowedModules = perms.stream()
                    .map(RolePermission::getModule)
                    .collect(Collectors.toSet());
        } else {
            allowedModules = Collections.emptySet();
        }

        // 系统管理菜单可见性：tenant_admin 可见 users/roles，普通用户不可见
        // admin 上面已处理
        Set<String> allowedSystemPaths = new HashSet<>();
        if (user != null && "tenant_admin".equals(user.getRole())) {
            allowedSystemPaths.add("/users");
            allowedSystemPaths.add("/roles");
        }

        List<Menu> allMenus = menuMapper.selectList(
                new LambdaQueryWrapper<Menu>()
                        .eq(Menu::getVisible, 1)
                        .orderByAsc(Menu::getSortOrder));

        // 过滤
        List<Menu> filtered = allMenus.stream()
                .filter(m -> {
                    if (m.getModule() != null) {
                        return allowedModules.contains(m.getModule());
                    }
                    // module 为 NULL 的非顶级节点保留（由父节点剪枝决定）
                    if (m.getParentId() != null) return true;
                    // 顶级且 module 为 NULL：检查是否在允许的系统路径中
                    return allowedSystemPaths.contains(m.getPath());
                })
                .collect(Collectors.toList());

        return buildTreeAndPrune(filtered);
    }

    /**
     * 构建菜单树（不剪枝）—— 将平铺的菜单列表按 parentId 组装为树形结构。
     */
    private List<Menu> buildTree(List<Menu> menus) {
        Map<Long, Menu> map = new HashMap<>();
        List<Menu> roots = new ArrayList<>();

        for (Menu m : menus) {
            map.put(m.getId(), m);
        }
        for (Menu m : menus) {
            if (m.getParentId() != null && map.containsKey(m.getParentId())) {
                map.get(m.getParentId()).getChildren().add(m);
            } else if (m.getParentId() == null) {
                roots.add(m);
            }
        }
        // 按 sortOrder 排序
        roots.sort(Comparator.comparingInt(m -> m.getSortOrder() != null ? m.getSortOrder() : 0));
        return roots;
    }

    /**
     * 构建菜单树并剪枝 —— 移除所有无子节点的纯分组节点（module==NULL 且 children 为空）。
     */
    private List<Menu> buildTreeAndPrune(List<Menu> menuList) {
        Map<Long, Menu> map = new HashMap<>();
        for (Menu m : menuList) map.put(m.getId(), m);

        List<Menu> roots = new ArrayList<>();
        for (Menu m : menuList) {
            if (m.getParentId() != null && map.containsKey(m.getParentId())) {
                map.get(m.getParentId()).getChildren().add(m);
            } else if (m.getParentId() == null) {
                roots.add(m);
            }
        }

        // 递归剪枝并排序
        return roots.stream()
                .filter(r -> keepNode(r))
                .sorted(Comparator.comparingInt(m -> m.getSortOrder() != null ? m.getSortOrder() : 0))
                .collect(Collectors.toList());
    }

    private boolean keepNode(Menu node) {
        if (node.getChildren() == null || node.getChildren().isEmpty()) {
            return node.getModule() != null; // 叶子节点：有模块就保留
        }
        // 递归过滤子节点
        node.setChildren(
            node.getChildren().stream()
                .filter(c -> keepNode(c))
                .sorted(Comparator.comparingInt(m -> m.getSortOrder() != null ? m.getSortOrder() : 0))
                .collect(Collectors.toList())
        );
        // 分组节点：有可见子节点就保留
        return !node.getChildren().isEmpty();
    }
}
