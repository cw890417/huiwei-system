package com.huiwei.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.huiwei.common.context.TenantContext;
import com.huiwei.common.entity.User;
import com.huiwei.common.exception.BusinessException;
import com.huiwei.common.mapper.UserMapper;
import com.huiwei.user.dto.UserSaveRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 用户管理服务 —— 负责用户的 CRUD 操作。
 *
 * <p>支持两种管理模式：
 * <ul>
 *   <li><b>平台管理员</b>：可跨公司管理用户，可指定 tenantId</li>
 *   <li><b>公司管理员</b>：只能管理本公司的用户，tenantId 自动从 TenantContext 获取</li>
 * </ul>
 *
 * <p>安全约定：
 * <ul>
 *   <li>密码通过 BCrypt 加密存储</li>
 *   <li>用户名全局唯一，创建时会校验重复</li>
 *   <li>平台管理员（role=admin）不可被删除</li>
 * </ul>
 */
@Service
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 分页查询用户列表。
     *
     * <p>平台管理员可以查看所有公司的用户或按公司筛选；
     * 公司管理员只能查看本公司的用户（通过 TenantContext 限定范围）。
     *
     * @param pageNum        页码
     * @param size           每页大小
     * @param keyword        按用户名或姓名模糊搜索的关键词
     * @param tenantId       按公司筛选（仅平台管理员有效）
     * @param isPlatformAdmin 是否为平台管理员
     * @return 分页结果，按创建时间倒序
     */
    public IPage<User> page(int pageNum, int size, String keyword, Long tenantId, boolean isPlatformAdmin) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        // 关键字模糊搜索：匹配用户名或真实姓名
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(User::getUsername, keyword).or().like(User::getRealName, keyword));
        }
        // 公司管理员只能看本公司的用户
        if (!isPlatformAdmin) {
            wrapper.eq(User::getTenantId, TenantContext.get());
        } else if (tenantId != null) {
            // 平台管理员可以按公司筛选
            wrapper.eq(User::getTenantId, tenantId);
        }
        wrapper.orderByDesc(User::getCreatedAt);
        return userMapper.selectPage(new Page<>(pageNum, size), wrapper);
    }

    /**
     * 根据 ID 查询单个用户。
     *
     * @param id 用户ID
     * @return 用户实体，未找到时返回 null
     */
    public User getById(Long id) {
        return userMapper.selectById(id);
    }

    /**
     * 创建用户。
     *
     * <p>会校验用户名是否已存在，存在则抛出 BusinessException。
     * 密码通过 BCrypt 加密后存储。
     *
     * @param req            用户创建请求
     * @param isPlatformAdmin 是否为平台管理员（决定 tenantId 来源）
     * @return 创建成功的用户实体（包含自增ID）
     * @throws BusinessException 如果用户名已存在
     */
    @Transactional
    public User create(UserSaveRequest req, boolean isPlatformAdmin) {
        // 校验用户名唯一性
        if (userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, req.getUsername())) > 0) {
            throw new BusinessException("用户名已存在");
        }
        User user = new User();
        user.setUsername(req.getUsername());
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setRealName(req.getRealName());
        user.setRole(req.getRole() != null ? req.getRole() : "viewer"); // 默认为只读用户
        user.setStatus(req.getStatus() != null ? req.getStatus() : 1); // 默认启用
        user.setExpiredAt(req.getExpiredAt());

        // 平台管理员可指定公司，公司管理员则使用当前租户
        if (isPlatformAdmin && req.getTenantId() != null) {
            user.setTenantId(req.getTenantId());
        } else {
            user.setTenantId(TenantContext.get());
        }
        user.setRoleId(req.getRoleId());
        userMapper.insert(user);
        return user;
    }

    /**
     * 更新用户信息。
     *
     * <p>仅更新提供的字段：姓名、角色标识、角色ID、状态、到期时间。
     * 密码仅在提供时才更新（用于修改密码场景）。
     * 用户名不可修改。
     *
     * @param id  用户ID
     * @param req 用户更新请求（仅非 null 字段会被更新）
     * @return 更新后的用户实体
     * @throws BusinessException 如果用户不存在
     */
    @Transactional
    public User update(Long id, UserSaveRequest req) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setRealName(req.getRealName());
        if (req.getRole() != null) {
            user.setRole(req.getRole());
        }
        user.setRoleId(req.getRoleId());
        user.setStatus(req.getStatus());
        user.setExpiredAt(req.getExpiredAt());
        // 密码只在提供非空值时更新（更新时密码为可选字段）
        if (StringUtils.hasText(req.getPassword())) {
            user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        }
        userMapper.updateById(user);
        return userMapper.selectById(id);
    }

    /**
     * 删除用户。
     *
     * <p>保护性限制：平台管理员（role=admin）不可删除。
     *
     * @param id 用户ID
     * @throws BusinessException 如果用户不存在或是平台管理员
     */
    @Transactional
    public void delete(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        // 保护平台管理员不被删除
        if ("admin".equals(user.getRole())) {
            throw new BusinessException("不能删除平台管理员");
        }
        userMapper.deleteById(id);
    }
}
