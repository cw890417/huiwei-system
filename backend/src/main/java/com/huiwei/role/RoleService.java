package com.huiwei.role;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.huiwei.common.context.TenantContext;
import com.huiwei.common.entity.User;
import com.huiwei.common.exception.BusinessException;
import com.huiwei.common.mapper.UserMapper;
import com.huiwei.role.dto.RoleSaveRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 角色管理服务 —— 负责角色的 CRUD 及模块权限的维护。
 *
 * <p>所有角色操作均限定在当前租户范围内（通过 {@link TenantContext} 获取 tenantId），
 * 确保不同公司的角色数据相互隔离。
 *
 * <p>权限存储设计：
 * <ul>
 *   <li>每个角色针对每个模块有一条独立的权限记录</li>
 *   <li>更新角色权限时，先删除旧权限再插入新权限（全量替换策略）</li>
 *   <li>删除角色前会检查是否有用户关联该角色，有则拒绝删除</li>
 * </ul>
 */
@Service
public class RoleService {

    private final RoleMapper roleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final UserMapper userMapper;

    public RoleService(RoleMapper roleMapper, RolePermissionMapper rolePermissionMapper, UserMapper userMapper) {
        this.roleMapper = roleMapper;
        this.rolePermissionMapper = rolePermissionMapper;
        this.userMapper = userMapper;
    }

    /**
     * 查询当前租户下的所有角色列表。
     *
     * @return 当前租户的角色列表
     */
    public List<Role> listByTenant() {
        Long tenantId = TenantContext.get();
        return roleMapper.selectList(
                new LambdaQueryWrapper<Role>().eq(Role::getTenantId, tenantId));
    }

    /**
     * 根据 ID 查询单个角色。
     *
     * @param id 角色ID
     * @return 角色实体，未找到时返回 null
     */
    public Role getById(Long id) {
        return roleMapper.selectById(id);
    }

    /**
     * 查询指定角色的所有模块权限。
     *
     * @param roleId 角色ID
     * @return 权限记录列表
     */
    public List<RolePermission> getPermissions(Long roleId) {
        return rolePermissionMapper.selectList(
                new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, roleId));
    }

    /**
     * 创建角色并分配模块权限。
     *
     * @param req 包含角色名称、描述和权限列表的请求
     * @return 创建成功的角色实体（包含自增ID）
     */
    @Transactional
    public Role create(RoleSaveRequest req) {
        Long tenantId = TenantContext.get();
        Role role = new Role();
        role.setTenantId(tenantId);
        role.setName(req.getName());
        role.setDescription(req.getDescription());
        roleMapper.insert(role);
        // 保存权限列表（如果提供了的话）
        savePermissions(role.getId(), req.getPermissions());
        return role;
    }

    /**
     * 更新角色信息及其权限（全量替换策略）。
     *
     * <p>先删除该角色的所有旧权限，再插入请求中的新权限列表。
     *
     * @param id  角色ID
     * @param req 包含更新后角色名称、描述和权限列表的请求
     * @return 更新后的角色实体
     * @throws BusinessException 如果角色不存在
     */
    @Transactional
    public Role update(Long id, RoleSaveRequest req) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        role.setName(req.getName());
        role.setDescription(req.getDescription());
        roleMapper.updateById(role);
        // 删除旧权限，再插入新权限（全量替换）
        rolePermissionMapper.delete(
                new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, id));
        savePermissions(id, req.getPermissions());
        return role;
    }

    /**
     * 删除角色及其权限。
     *
     * <p>删除前会检查是否有用户关联该角色，如果有关联用户则抛出异常拒绝删除，
     * 防止误删导致用户失去角色。
     *
     * @param id 角色ID
     * @throws BusinessException 如果该角色下还有用户
     */
    @Transactional
    public void delete(Long id) {
        // 检查是否有用户关联此角色
        long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getRoleId, id));
        if (count > 0) {
            throw new BusinessException("该角色下还有 " + count + " 个用户，请先移除用户");
        }
        // 删除角色权限
        rolePermissionMapper.delete(
                new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, id));
        // 删除角色
        roleMapper.deleteById(id);
    }

    /**
     * 保存模块权限列表。
     *
     * <p>仅处理格式为 {@code "module:level"} 且 level 为 {@code r} 或 {@code rw} 的有效条目，
     * 格式不正确的条目会被静默忽略，避免因配置错误导致异常。
     *
     * @param roleId      角色ID
     * @param permissions 权限列表，格式为 "module:level"，可为 null 或空
     */
    private void savePermissions(Long roleId, List<String> permissions) {
        if (permissions == null || permissions.isEmpty()) {
            return;
        }
        for (String perm : permissions) {
            String[] parts = perm.split(":");
            // 只处理格式正确且级别为 r 或 rw 的权限条目
            if (parts.length == 2 && ("r".equals(parts[1]) || "rw".equals(parts[1]))) {
                RolePermission rp = new RolePermission();
                rp.setRoleId(roleId);
                rp.setModule(parts[0]);
                rp.setPermLevel(parts[1]);
                rolePermissionMapper.insert(rp);
            }
        }
    }
}
