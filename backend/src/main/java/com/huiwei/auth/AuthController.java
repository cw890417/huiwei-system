package com.huiwei.auth;

import com.huiwei.auth.dto.LoginRequest;
import com.huiwei.auth.dto.LoginResponse;
import com.huiwei.common.dto.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

/**
 * 认证控制器 —— 处理登录和用户身份相关的 HTTP 请求。
 *
 * <p>该控制器映射到 {@code /api/v1/auth} 路径下，提供：
 * <ul>
 *   <li>用户登录接口（POST /login）</li>
 *   <li>获取当前登录用户信息接口（GET /me）</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    /**
     * 构造函数注入认证服务。
     *
     * @param authService 认证业务逻辑服务
     */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 用户登录接口。
     *
     * <p>接收用户名和密码，验证身份后返回 JWT Token 及用户基本信息。
     * 请求体通过 {@code @Valid} 注解自动触发 Jakarta Bean Validation 校验。
     *
     * @param request 登录请求体，包含用户名和密码（均不能为空）
     * @return 统一响应格式，data 中包含 Token、真实姓名和角色
     */
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request));
    }

    /**
     * 获取当前登录用户信息。
     *
     * <p>Spring Security 从请求头中的 JWT Token 解析出用户身份后，
     * 会自动将 Principal 注入到该方法参数中。
     *
     * @param principal 当前认证用户主体，未登录时为 null
     * @return 统一响应格式，data 为当前用户名；未登录时返回 "anonymous"
     */
    @GetMapping("/me")
    public ApiResponse<String> me(Principal principal) {
        return ApiResponse.success(principal != null ? principal.getName() : "anonymous");
    }
}
