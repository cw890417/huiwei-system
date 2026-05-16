package com.huiwei.menu;

import com.huiwei.common.dto.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/**
 * 菜单管理 REST 控制器 —— 提供菜单树的查询 API。
 *
 * <p>接口路径前缀：{@code /api/v1/menus}
 *
 * <p>接口说明：
 * <ul>
 *   <li>{@code GET /} —— 获取全量菜单树（配置角色权限时使用）</li>
 *   <li>{@code GET /user} —— 获取当前用户的可见菜单树（侧边栏使用）</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1/menus")
public class MenuController {

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    /**
     * 获取全量菜单树（所有 visible=1 的菜单项）。
     *
     * @return 全量菜单树列表
     */
    @GetMapping
    public ApiResponse<List<Menu>> list() {
        return ApiResponse.success(menuService.getFullMenuTree());
    }

    /**
     * 获取当前登录用户可见的菜单树，根据角色权限过滤。
     *
     * @param principal 当前认证用户
     * @return 用户可见的菜单树列表
     */
    @GetMapping("/user")
    public ApiResponse<List<Menu>> userMenus(Principal principal) {
        String username = principal != null ? principal.getName() : null;
        return ApiResponse.success(menuService.getUserMenuTree(username));
    }
}
