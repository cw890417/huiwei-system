package com.huiwei.auth;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.huiwei.auth.dto.LoginRequest;
import com.huiwei.auth.dto.LoginResponse;
import com.huiwei.auth.dto.UserInfo;
import com.huiwei.common.entity.LoginLog;
import com.huiwei.common.entity.User;
import com.huiwei.common.exception.BusinessException;
import com.huiwei.common.mapper.LoginLogMapper;
import com.huiwei.common.mapper.UserMapper;
import com.huiwei.common.security.JwtTokenProvider;
import com.huiwei.tenant.Tenant;
import com.huiwei.tenant.TenantMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 认证服务 —— 封装登录业务逻辑，包括用户校验、密码验证、公司/个人到期检查、
 * 登录日志记录和 Token 生成。
 *
 * <p>整个登录流程：
 * <ol>
 *   <li>根据用户名查询用户</li>
 *   <li>检查账号是否存在、是否被禁用</li>
 *   <li>验证密码是否匹配（BCrypt 加密比对）</li>
 *   <li>检查所属公司状态和到期时间（非平台管理员）</li>
 *   <li>检查个人账号到期时间</li>
 *   <li>记录登录日志</li>
 *   <li>生成 JWT Token 并返回登录响应（含到期提醒）</li>
 * </ol>
 */
@Service
public class AuthService {

    private final UserMapper userMapper;
    private final TenantMapper tenantMapper;
    private final LoginLogMapper loginLogMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final HttpServletRequest request;

    /**
     * 构造函数注入所需依赖。
     *
     * @param userMapper         用户数据访问层
     * @param tenantMapper       租户数据访问层
     * @param loginLogMapper     登录日志数据访问层
     * @param passwordEncoder    密码编码器（BCrypt）
     * @param jwtTokenProvider   JWT Token 生成与解析工具
     * @param request            HTTP 请求对象（用于获取客户端IP）
     */
    public AuthService(UserMapper userMapper, TenantMapper tenantMapper,
                       LoginLogMapper loginLogMapper, PasswordEncoder passwordEncoder,
                       JwtTokenProvider jwtTokenProvider, HttpServletRequest request) {
        this.userMapper = userMapper;
        this.tenantMapper = tenantMapper;
        this.loginLogMapper = loginLogMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.request = request;
    }

    /**
     * 用户登录 —— 校验用户名、密码、账号状态、公司状态、到期时间，成功则签发 JWT Token。
     *
     * <p>安全考虑：
     * <ul>
     *   <li>用户名不存在和密码错误返回相同的错误提示，防止用户名枚举攻击</li>
     *   <li>密码使用 BCrypt 加密比对，不存储明文密码</li>
     *   <li>禁用的账号（status == 0）明确提示"账号已被禁用"</li>
     *   <li>所属公司被禁用或已到期时拒绝登录</li>
     *   <li>距离到期7天内返回到期提醒消息</li>
     * </ul>
     *
     * @param req 登录请求，包含用户名和密码
     * @return 登录响应，包含 JWT Token、用户信息和到期提醒
     * @throws BusinessException 当用户不存在、密码错误、账号被禁用或公司到期时抛出
     */
    public LoginResponse login(LoginRequest req) {
        String clientIp = getClientIp();
        // 1. 根据用户名查询用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, req.getUsername()));

        // 2. 用户不存在 → 统一返回"用户名或密码错误"，防止用户名枚举
        if (user == null) {
            logLogin(null, req.getUsername(), clientIp, "failed", "用户名或密码错误");
            throw new BusinessException("用户名或密码错误");
        }
        // 3. 检查账号状态：status == 0 表示账号已被禁用
        if (user.getStatus() != null && user.getStatus() == 0) {
            logLogin(user.getId(), req.getUsername(), clientIp, "disabled", "账号已被禁用");
            throw new BusinessException("账号已被禁用");
        }
        // 4. BCrypt 密码比对
        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            logLogin(user.getId(), req.getUsername(), clientIp, "failed", "用户名或密码错误");
            throw new BusinessException("用户名或密码错误");
        }

        // 5. 检查公司状态（非平台管理员需检查所属公司）
        String expiryWarning = null;
        if (user.getTenantId() != null) {
            Tenant tenant = tenantMapper.selectById(user.getTenantId());
            if (tenant == null || tenant.getStatus() == 0) {
                logLogin(user.getId(), req.getUsername(), clientIp, "disabled", "所属公司已被禁用");
                throw new BusinessException("所属公司已被禁用");
            }
            // 检查公司是否已到期
            if (tenant.getExpiredAt() != null && tenant.getExpiredAt().isBefore(LocalDateTime.now())) {
                logLogin(user.getId(), req.getUsername(), clientIp, "expired", "所属公司已到期");
                throw new BusinessException("所属公司已到期，请联系管理员");
            }
            // 距离到期7天内给出提醒
            if (tenant.getExpiredAt() != null) {
                long daysLeft = ChronoUnit.DAYS.between(LocalDateTime.now(), tenant.getExpiredAt());
                if (daysLeft >= 0 && daysLeft <= 7) {
                    expiryWarning = "贵公司账号将在 " + daysLeft + " 天后到期，请及时续费";
                }
            }
        }

        // 6. 检查个人账号到期
        if (user.getExpiredAt() != null && user.getExpiredAt().isBefore(LocalDateTime.now())) {
            logLogin(user.getId(), req.getUsername(), clientIp, "expired", "个人账号已到期");
            throw new BusinessException("个人账号已到期，请联系管理员");
        }
        if (user.getExpiredAt() != null && expiryWarning == null) {
            long daysLeft = ChronoUnit.DAYS.between(LocalDateTime.now(), user.getExpiredAt());
            if (daysLeft >= 0 && daysLeft <= 7) {
                expiryWarning = "您的账号将在 " + daysLeft + " 天后到期";
            }
        }

        // 7. 登录成功，记录日志
        logLogin(user.getId(), req.getUsername(), clientIp, "success", null);
        // 8. 生成包含 tenantId 和 roleId 的 JWT Token
        String token = jwtTokenProvider.generateToken(
                user.getId(), user.getUsername(), user.getRole(), user.getTenantId(), user.getRoleId());
        UserInfo userInfo = new UserInfo(user.getId(), user.getUsername(),
                user.getRealName(), user.getRole(), user.getTenantId(), user.getRoleId());
        return new LoginResponse(token, userInfo, expiryWarning);
    }

    /**
     * 记录登录日志到数据库。
     *
     * @param userId   用户ID（登录失败时可能为 null）
     * @param username 登录用户名
     * @param ip       客户端IP地址
     * @param result   登录结果：success / failed / disabled / expired
     * @param message  附加信息（如失败原因）
     */
    private void logLogin(Long userId, String username, String ip, String result, String message) {
        LoginLog log = new LoginLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setIp(ip);
        log.setResult(result);
        log.setMessage(message);
        loginLogMapper.insert(log);
    }

    /**
     * 获取客户端真实IP地址。
     *
     * <p>优先从 X-Forwarded-For 请求头获取（适用于反向代理场景），
     * 如果没有则从 request.getRemoteAddr() 获取。
     *
     * @return 客户端IP地址字符串
     */
    private String getClientIp() {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isEmpty()) return xff.split(",")[0].trim();
        return request.getRemoteAddr();
    }
}
