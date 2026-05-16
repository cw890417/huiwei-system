package com.huiwei.tenant;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.huiwei.common.entity.User;
import com.huiwei.common.exception.BusinessException;
import com.huiwei.common.mapper.UserMapper;
import com.huiwei.role.Role;
import com.huiwei.role.RoleMapper;
import com.huiwei.role.RolePermission;
import com.huiwei.role.RolePermissionMapper;
import com.huiwei.tenant.dto.TenantCreateRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 租户（公司）管理服务 —— 负责公司的 CRUD、创建时的初始化流程（角色、权限、管理员）。
 *
 * <p>创建公司是一个复合事务：
 * <ol>
 *   <li>插入公司记录</li>
 *   <li>创建默认"管理员"角色</li>
 *   <li>为管理员角色分配所有模块的读写权限</li>
 *   <li>创建公司管理员用户账号</li>
 * </ol>
 * 所有步骤在同一事务中执行，任何一步失败都会回滚。
 */
@Service
public class TenantService {

    private final TenantMapper tenantMapper;
    private final RoleMapper roleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    /** 系统支持的所有模块列表，创建公司时默认分配全部模块权限 */
    private static final List<String> ALL_MODULES = List.of(
            "dashboard", "inventory", "leaders", "orders", "products",
            "packing", "shipping", "finance", "history", "aftersales", "dict");

    public TenantService(TenantMapper tenantMapper, RoleMapper roleMapper,
                         RolePermissionMapper rolePermissionMapper,
                         UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.tenantMapper = tenantMapper;
        this.roleMapper = roleMapper;
        this.rolePermissionMapper = rolePermissionMapper;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 分页查询公司列表，支持按公司名称模糊搜索。
     *
     * @param page    页码（从 1 开始）
     * @param size    每页大小
     * @param keyword 按公司名称搜索的关键词，可为 null
     * @return 分页结果，按创建时间倒序排列
     */
    public IPage<Tenant> page(int page, int size, String keyword) {
        LambdaQueryWrapper<Tenant> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Tenant::getName, keyword);
        }
        wrapper.orderByDesc(Tenant::getCreatedAt);
        return tenantMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /**
     * 根据 ID 查询单个公司。
     *
     * @param id 公司ID
     * @return 公司实体，未找到时返回 null
     */
    public Tenant getById(Long id) {
        return tenantMapper.selectById(id);
    }

    /**
     * 创建公司（复合事务）。
     *
     * <p>同时完成以下初始化操作：
     * <ul>
     *   <li>创建默认管理员角色（名称为"管理员"）</li>
     *   <li>为管理员角色分配所有模块的读写权限</li>
     *   <li>创建初始管理员用户</li>
     * </ul>
     *
     * @param req 包含公司信息和管理员信息的创建请求
     * @return 创建成功的公司实体（包含自增ID）
     */
    @Transactional
    public Tenant create(TenantCreateRequest req) {
        // 1. 创建租户公司记录
        Tenant tenant = new Tenant();
        tenant.setName(req.getName());
        tenant.setContactName(req.getContactName());
        tenant.setContactPhone(req.getContactPhone());
        tenant.setExpiredAt(req.getExpiredAt());
        tenant.setStatus(1); // 1=启用
        tenantMapper.insert(tenant);

        // 2. 创建默认管理员角色
        Role role = new Role();
        role.setTenantId(tenant.getId());
        role.setName("管理员");
        role.setDescription("默认管理员角色，拥有所有模块权限");
        roleMapper.insert(role);

        // 3. 为管理员角色分配所有模块的读写权限
        for (String module : ALL_MODULES) {
            RolePermission rp = new RolePermission();
            rp.setRoleId(role.getId());
            rp.setModule(module);
            rp.setPermLevel("rw"); // rw=读写
            rolePermissionMapper.insert(rp);
        }

        // 4. 创建公司管理员用户
        User admin = new User();
        admin.setUsername(req.getAdminUsername());
        admin.setPasswordHash(passwordEncoder.encode(req.getAdminPassword()));
        admin.setRealName(req.getAdminRealName());
        admin.setRole("tenant_admin"); // 公司管理员角色标识
        admin.setTenantId(tenant.getId());
        admin.setRoleId(role.getId());
        admin.setStatus(1); // 1=启用
        userMapper.insert(admin);

        return tenant;
    }

    /**
     * 更新公司信息。
     *
     * @param id   公司ID
     * @param data 要更新的字段（通过 MyBatis-Plus updateById 更新非 null 字段）
     * @return 更新后的公司实体
     * @throws BusinessException 如果公司不存在
     */
    public Tenant update(Long id, Tenant data) {
        Tenant tenant = tenantMapper.selectById(id);
        if (tenant == null) {
            throw new BusinessException("公司不存在");
        }
        data.setId(id);
        tenantMapper.updateById(data);
        return tenantMapper.selectById(id);
    }

    /**
     * 删除公司及其关联数据（用户、角色、权限）。
     *
     * <p>删除顺序：用户 -> 角色权限 -> 角色 -> 公司，确保外键约束不冲突。
     * 整个操作在事务中执行。
     *
     * @param id 公司ID
     */
    @Transactional
    public void delete(Long id) {
        // 删除该公司下的所有用户
        List<User> users = userMapper.selectList(
                new LambdaQueryWrapper<User>().eq(User::getTenantId, id));
        for (User u : users) {
            userMapper.deleteById(u.getId());
        }
        // 删除该公司下的所有角色及其权限
        List<Role> roles = roleMapper.selectList(
                new LambdaQueryWrapper<Role>().eq(Role::getTenantId, id));
        for (Role r : roles) {
            rolePermissionMapper.delete(
                    new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, r.getId()));
            roleMapper.deleteById(r.getId());
        }
        // 删除公司
        tenantMapper.deleteById(id);
    }
}
