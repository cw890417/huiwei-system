package com.huiwei.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT Token 提供者 —— 负责 Token 的生成、解析和验证。
 *
 * <p>使用 HMAC-SHA 算法进行签名，密钥和有效期通过配置文件注入。
 * 配置文件示例（application.yml）：
 * <pre>{@code
 * jwt:
 *   secret: your-256-bit-secret-key-must-be-at-least-32-bytes
 *   expiration: 86400000  # 24小时，单位毫秒
 * }</pre>
 *
 * <p>Token 中包含的自定义声明（Claims）：
 * <ul>
 *   <li>{@code sub (subject)} —— 用户名</li>
 *   <li>{@code userId} —— 用户主键 ID</li>
 *   <li>{@code role} —— 用户角色</li>
 *   <li>{@code iat (issuedAt)} —— Token 签发时间</li>
 *   <li>{@code exp (expiration)} —— Token 过期时间</li>
 * </ul>
 */
@Component
public class JwtTokenProvider {

    /** HMAC 签名密钥，从配置的 secret 字符串派生 */
    private final SecretKey key;

    /** Token 有效期，单位毫秒（从配置注入） */
    private final long expiration;

    /**
     * 构造函数 —— 从配置文件读取密钥和过期时间，初始化签名密钥。
     *
     * <p>使用 {@link Keys#hmacShaKeyFor(byte[])} 根据原始字节生成 HMAC-SHA 密钥，
     * 密钥长度必须至少 256 位（32 字节），否则会抛出 WeakKeyException。
     *
     * @param secret     配置文件中的 {@code jwt.secret} 值
     * @param expiration 配置文件中的 {@code jwt.expiration} 值，单位毫秒
     */
    public JwtTokenProvider(@Value("${jwt.secret}") String secret,
                            @Value("${jwt.expiration}") long expiration) {
        // 使用 UTF-8 编码将密钥字符串转换为字节，生成 HMAC-SHA 签名密钥
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    /**
     * 生成 JWT Token。
     *
     * <p>Token 的构建步骤：
     * <ol>
     *   <li>设置主题（subject）为用户名</li>
     *   <li>添加自定义声明：userId 和 role</li>
     *   <li>设置签发时间（issuedAt）为当前时间</li>
     *   <li>设置过期时间（expiration）为当前时间 + 配置的有效期</li>
     *   <li>使用 HMAC-SHA 密钥签名</li>
     * </ol>
     *
     * @param userId   用户主键 ID，存入 Token 的自定义声明中
     * @param username 用户名，作为 Token 的 subject
     * @param role     用户角色，存入 Token 的自定义声明中
     * @param tenantId 所属公司ID，存入 Token 的自定义声明中
     * @param roleId   角色ID，存入 Token 的自定义声明中
     * @return 签名后的 JWT Token 字符串（三段 Base64 用 '.' 分隔）
     */
    public String generateToken(Long userId, String username, String role, Long tenantId, Long roleId) {
        Date now = new Date();
        // 计算过期时间 = 当前时间 + 有效期
        Date expiryDate = new Date(now.getTime() + expiration);
        return Jwts.builder()
                .subject(username)           // 主题 = 用户名
                .claim("userId", userId)     // 自定义声明：用户ID
                .claim("role", role)         // 自定义声明：角色
                .claim("tenantId", tenantId) // 自定义声明：所属公司ID
                .claim("roleId", roleId)     // 自定义声明：角色ID
                .issuedAt(now)               // 签发时间
                .expiration(expiryDate)      // 过期时间
                .signWith(key)               // HMAC-SHA 签名
                .compact();                  // 构建为紧凑的 URL 安全字符串
    }

    /**
     * 解析 JWT Token 并返回其声明内容（Claims）。
     *
     * <p>使用 JJWT 库的解析器，验证签名并解析 Token 的 payload 部分。
     * 如果 Token 签名无效、已过期或格式错误，会抛出异常。
     *
     * @param token JWT Token 字符串
     * @return Token 中的声明（Claims），包含 subject、userId、role、过期时间等
     * @throws JwtException 当 Token 签名无效、已过期或格式错误时抛出
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key)             // 设置验证密钥
                .build()
                .parseSignedClaims(token)     // 解析并验证 Token
                .getPayload();               // 获取 payload（声明部分）
    }

    /**
     * 验证 JWT Token 是否有效。
     *
     * <p>验证逻辑：尝试解析 Token，如果解析成功则视为有效。
     * 以下情况 Token 会被判定为无效：
     * <ul>
     *   <li>签名不匹配（被篡改）</li>
     *   <li>Token 已过期</li>
     *   <li>Token 格式不正确（非 JWT 格式）</li>
     *   <li>Token 参数为空</li>
     * </ul>
     *
     * @param token JWT Token 字符串
     * @return true 表示 Token 有效，false 表示无效
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            // 签名无效、过期、格式错误或参数为空 → Token 无效
            return false;
        }
    }
}
