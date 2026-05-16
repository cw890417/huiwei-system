package com.huiwei.tenant;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.huiwei.common.dto.ApiResponse;
import com.huiwei.tenant.dto.TenantCreateRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 租户管理 REST 控制器 —— 提供公司/租户的 CRUD API。
 *
 * <p>接口路径前缀：{@code /api/v1/tenants}
 *
 * <p>接口说明：
 * <ul>
 *   <li>{@code GET /} —— 分页查询公司列表</li>
 *   <li>{@code GET /{id}} —— 查询单个公司详情</li>
 *   <li>{@code POST /} —— 创建公司（含初始化管理员）</li>
 *   <li>{@code PUT /{id}} —— 更新公司信息</li>
 *   <li>{@code DELETE /{id}} —— 删除公司及其关联数据</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1/tenants")
public class TenantController {

    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    /**
     * 分页查询公司列表。
     *
     * @param page    页码，默认 1
     * @param size    每页大小，默认 20
     * @param keyword 按公司名称搜索的关键词，可选
     * @return 公司分页数据
     */
    @GetMapping
    public ApiResponse<IPage<Tenant>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword) {
        return ApiResponse.success(tenantService.page(page, size, keyword));
    }

    /**
     * 根据 ID 查询公司详情。
     *
     * @param id 公司ID
     * @return 公司实体
     */
    @GetMapping("/{id}")
    public ApiResponse<Tenant> get(@PathVariable Long id) {
        return ApiResponse.success(tenantService.getById(id));
    }

    /**
     * 创建公司（含初始化管理员角色和用户）。
     *
     * @param req 包含公司信息和管理员信息的创建请求，需通过 JSR-303 校验
     * @return 创建成功后的公司实体
     */
    @PostMapping
    public ApiResponse<Tenant> create(@Valid @RequestBody TenantCreateRequest req) {
        return ApiResponse.success(tenantService.create(req));
    }

    /**
     * 更新公司信息。
     *
     * @param id   公司ID
     * @param data 要更新的公司字段
     * @return 更新后的公司实体
     */
    @PutMapping("/{id}")
    public ApiResponse<Tenant> update(@PathVariable Long id, @RequestBody Tenant data) {
        return ApiResponse.success(tenantService.update(id, data));
    }

    /**
     * 删除公司及其关联的用户、角色、权限数据。
     *
     * @param id 公司ID
     * @return 空响应表示成功
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        tenantService.delete(id);
        return ApiResponse.success();
    }
}
