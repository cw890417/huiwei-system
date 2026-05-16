package com.huiwei.auth;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.huiwei.auth.dto.LoginRequest;
import com.huiwei.auth.dto.LoginResponse;
import com.huiwei.common.entity.User;
import com.huiwei.common.exception.BusinessException;
import com.huiwei.common.mapper.UserMapper;
import com.huiwei.common.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 认证服务 —— 封装登录业务逻辑，包括用户校验、密码验证和 Token 生成。
 *
 * <p>整个登录流程：
 * <ol>
 *   <li>根据用户名查询用户</li>
 *   <li>检查账号是否存在</li>
 *   <li>检查账号状态是否正常（status != 0）</li>
 *   <li>验证密码是否匹配（BCrypt 加密比对）</li>
 *   <li>生成 JWT Token 并返回登录响应</li>
 * </ol>
 */
@Service
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * 构造函数注入所需依赖。
     *
     * @param userMapper      用户数据访问层
     * @param passwordEncoder 密码编码器（BCrypt）
     * @param jwtTokenProvider JWT Token 生成与解析工具
     */
    public AuthService(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    /**
     * 用户登录 —— 校验用户名、密码、账号状态，成功则签发 JWT Token。
     *
     * <p>安全考虑：
     * <ul>
     *   <li>用户名不存在和密码错误返回相同的错误提示，防止用户名枚举攻击</li>
     *   <li>密码使用 BCrypt 加密比对，不存储明文密码</li>
     *   <li>禁用的账号（status == 0）明确提示"账号已被禁用"</li>
     * </ul>
     *
     * @param request 登录请求，包含用户名和密码
     * @return 登录响应，包含 JWT Token、用户真实姓名和角色
     * @throws BusinessException 当用户不存在、密码错误或账号被禁用时抛出
     */
    public LoginResponse login(LoginRequest request) {
        // 1. 根据用户名查询用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        // 2. 用户不存在 → 统一返回"用户名或密码错误"，防止用户名枚举
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        // 3. 检查账号状态：status == 0 表示账号已被禁用
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }
        // 4. BCrypt 密码比对
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException("用户名或密码错误");
        }
        // 5. 密码验证通过，生成 JWT Token
        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername(), user.getRole());
        return new LoginResponse(token, user.getRealName(), user.getRole());
    }
}
