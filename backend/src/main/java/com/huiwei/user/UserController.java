package com.huiwei.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.huiwei.common.dto.ApiResponse;
import com.huiwei.common.entity.User;
import com.huiwei.common.mapper.UserMapper;
import com.huiwei.user.dto.UserSaveRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

/**
 * 用户管理 REST 控制器 —— 提供用户的 CRUD API。
 *
 * <p>接口路径前缀：{@code /api/v1/users}
 *
 * <p>支持平台管理员和公司管理员两种角色访问：
 * <ul>
 *   <li>平台管理员可查看和管理所有公司的用户</li>
 *   <li>公司管理员只能管理本公司的用户</li>
 * </ul>
 *
 * <p>接口说明：
 * <ul>
 *   <li>{@code GET /} —— 分页查询用户列表</li>
 *   <li>{@code GET /{id}} —— 查询单个用户详情</li>
 *   <li>{@code POST /} —— 创建用户</li>
 *   <li>{@code PUT /{id}} —— 更新用户信息</li>
 *   <li>{@code DELETE /{id}} —— 删除用户</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    /**
     * 判断当前登录用户是否为平台管理员。
     *
     * <p>通过查询数据库中的角色标识（role 字段为 "admin"）来判断。
     * 注意：每次请求都会查一次数据库，后续可优化为在 JWT Token 中携带角色信息。
     *
     * @param principal Spring Security 注入的当前用户身份
     * @return true 表示是平台管理员
     */
    private boolean isPlatformAdmin(Principal principal) {
        if (principal == null) {
            return false;
        }
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, principal.getName()));
        return user != null && "admin".equals(user.getRole());
    }

    /**
     * 分页查询用户列表。
     *
     * <p>平台管理员可查看所有公司的用户；公司管理员只能看到本公司的用户。
     *
     * @param page     页码，默认 1
     * @param size     每页大小，默认 20
     * @param keyword  按用户名或姓名模糊搜索，可选
     * @param tenantId 按公司筛选用户（仅平台管理员有效），可选
     * @param principal 当前登录用户
     * @return 用户分页数据
     */
    @GetMapping
    public ApiResponse<IPage<User>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long tenantId,
            Principal principal) {
        boolean platformAdmin = isPlatformAdmin(principal);
        return ApiResponse.success(userService.page(page, size, keyword, tenantId, platformAdmin));
    }

    /**
     * 根据 ID 查询用户详情。
     *
     * @param id 用户ID
     * @return 用户实体
     */
    @GetMapping("/{id}")
    public ApiResponse<User> get(@PathVariable Long id) {
        return ApiResponse.success(userService.getById(id));
    }

    /**
     * 创建用户。
     *
     * @param req       用户创建请求
     * @param principal 当前登录用户
     * @return 创建成功的用户实体
     */
    @PostMapping
    public ApiResponse<User> create(@Valid @RequestBody UserSaveRequest req, Principal principal) {
        return ApiResponse.success(userService.create(req, isPlatformAdmin(principal)));
    }

    /**
     * 更新用户信息。
     *
     * @param id  用户ID
     * @param req 用户更新请求
     * @return 更新后的用户实体
     */
    @PutMapping("/{id}")
    public ApiResponse<User> update(@PathVariable Long id, @Valid @RequestBody UserSaveRequest req) {
        return ApiResponse.success(userService.update(id, req));
    }

    /**
     * 删除用户。
     * 平台管理员不可被删除。
     *
     * @param id 用户ID
     * @return 空响应表示成功
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return ApiResponse.success();
    }
}
