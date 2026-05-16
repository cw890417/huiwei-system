# 权限管理系统 实施计划

> **Status: ✅ 已完成 (2026-05-16)** | 5 commits, 20 tasks

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 为 huiwei-system 引入多租户架构 + RBAC 权限控制，实现公司间数据隔离、页面级权限配置、公司和用户到期管理。

**Architecture:** MyBatis-Plus 租户插件自动注入 WHERE tenant_id；Spring Interceptor 验证 URL 模块权限；多租户上下文通过 ThreadLocal 传递；前端按权限动态隐藏菜单。

**Tech Stack:** Spring Boot 3.3.5, Java 21, MyBatis-Plus 3.5.9, MySQL 8.0, Vue 3, TypeScript, Element Plus, Pinia

---

### Task 1: 数据库迁移脚本

**Files:**
- Create: `backend/src/main/resources/db/migration/V2__permission_system.sql`

- [ ] **Step 1: 编写完整迁移 SQL**

```sql
-- V2: 权限管理系统 - 多租户 + RBAC

-- 1. 创建租户表
CREATE TABLE IF NOT EXISTS tenants (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '公司名称',
    contact_name VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    expired_at DATETIME COMMENT '到期时间，NULL=永不过期',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公司/租户表';

-- 2. 创建角色表
CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL COMMENT '所属公司ID',
    name VARCHAR(50) NOT NULL COMMENT '角色名称',
    description VARCHAR(200) COMMENT '角色描述',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_tenant (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 3. 创建角色权限明细表
CREATE TABLE IF NOT EXISTS role_permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_id BIGINT NOT NULL COMMENT '角色ID',
    module VARCHAR(50) NOT NULL COMMENT '模块标识',
    perm_level VARCHAR(10) NOT NULL COMMENT 'r=只读 rw=读写',
    INDEX idx_role (role_id),
    UNIQUE INDEX uk_role_module (role_id, module)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限明细表';

-- 4. 创建登录日志表
CREATE TABLE IF NOT EXISTS login_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT COMMENT '用户ID',
    username VARCHAR(50) COMMENT '尝试登录的用户名',
    ip VARCHAR(50) COMMENT '登录IP',
    result VARCHAR(20) NOT NULL COMMENT 'success/failed/expired/disabled',
    message VARCHAR(200) COMMENT '附加信息',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user (user_id),
    INDEX idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';

-- 5. 修改 users 表
ALTER TABLE users
    ADD COLUMN tenant_id BIGINT COMMENT '所属公司ID，平台管理员为NULL',
    ADD COLUMN role_id BIGINT COMMENT '角色ID',
    ADD COLUMN expired_at DATETIME COMMENT '个人到期时间，NULL=永不过期',
    ADD INDEX idx_tenant (tenant_id);

ALTER TABLE users DROP COLUMN permissions;

-- 6. 所有业务表新增 tenant_id
ALTER TABLE leaders ADD COLUMN tenant_id BIGINT NOT NULL DEFAULT 1;
ALTER TABLE categories ADD COLUMN tenant_id BIGINT NOT NULL DEFAULT 1;
ALTER TABLE products ADD COLUMN tenant_id BIGINT NOT NULL DEFAULT 1;
ALTER TABLE inventory ADD COLUMN tenant_id BIGINT NOT NULL DEFAULT 1;
ALTER TABLE inventory_deduct_detail ADD COLUMN tenant_id BIGINT NOT NULL DEFAULT 1;
ALTER TABLE order_batches ADD COLUMN tenant_id BIGINT NOT NULL DEFAULT 1;
ALTER TABLE orders ADD COLUMN tenant_id BIGINT NOT NULL DEFAULT 1;
ALTER TABLE confirmed_orders ADD COLUMN tenant_id BIGINT NOT NULL DEFAULT 1;
ALTER TABLE deferred_orders ADD COLUMN tenant_id BIGINT NOT NULL DEFAULT 1;
ALTER TABLE delivery_routes ADD COLUMN tenant_id BIGINT NOT NULL DEFAULT 1;
ALTER TABLE delivery_route_points ADD COLUMN tenant_id BIGINT NOT NULL DEFAULT 1;
ALTER TABLE dispatch_history ADD COLUMN tenant_id BIGINT NOT NULL DEFAULT 1;
ALTER TABLE vehicles ADD COLUMN tenant_id BIGINT NOT NULL DEFAULT 1;
ALTER TABLE finance_records ADD COLUMN tenant_id BIGINT NOT NULL DEFAULT 1;
ALTER TABLE delivery_fee_records ADD COLUMN tenant_id BIGINT NOT NULL DEFAULT 1;
ALTER TABLE after_sales_records ADD COLUMN tenant_id BIGINT NOT NULL DEFAULT 1;
ALTER TABLE archive_records ADD COLUMN tenant_id BIGINT NOT NULL DEFAULT 1;

-- 7. 插入默认公司
INSERT INTO tenants (id, name, contact_name) VALUES (1, '默认团队', '系统');

-- 8. 创建默认公司管理员角色（所有模块读写）
INSERT INTO roles (id, tenant_id, name, description) VALUES (1, 1, '管理员', '默认管理员角色，拥有所有模块权限');

-- 9. 给默认角色分配全部模块的读写权限
INSERT INTO role_permissions (role_id, module, perm_level) VALUES
(1, 'dashboard', 'rw'), (1, 'inventory', 'rw'), (1, 'leaders', 'rw'),
(1, 'orders', 'rw'), (1, 'products', 'rw'), (1, 'packing', 'rw'),
(1, 'shipping', 'rw'), (1, 'finance', 'rw'), (1, 'history', 'rw'),
(1, 'aftersales', 'rw'), (1, 'dict', 'rw');

-- 10. 创建公司管理员账号（默认团队）
INSERT INTO users (username, password_hash, real_name, role, tenant_id, role_id, status)
VALUES ('tenant_admin', '$2a$10$O7YYjvhcYGXHXbpRpsmaXOnsIZ3chIz1iRlvLyErfWV0aGh4cJWB6', '公司管理员', 'tenant_admin', 1, 1, 1);

-- 11. admin 标记为平台管理员（tenant_id 置 NULL）
UPDATE users SET tenant_id = NULL, role = 'admin' WHERE username = 'admin';
```

- [ ] **Step 2: 执行迁移脚本**

```bash
mysql -u root -phuiwei123 -h localhost huiwei < backend/src/main/resources/db/migration/V2__permission_system.sql
```

- [ ] **Step 3: 验证表结构**

```bash
mysql -u root -phuiwei123 -h localhost huiwei -e "SHOW CREATE TABLE tenants\G SHOW CREATE TABLE roles\G SHOW CREATE TABLE role_permissions\G SHOW CREATE TABLE login_logs\G"
mysql -u root -phuiwei123 -h localhost huiwei -e "DESC users;"
mysql -u root -phuiwei123 -h localhost huiwei -e "SELECT id, username, role, tenant_id FROM users;"
```

- [ ] **Step 4: 更新 schema.sql 并提交**

```bash
cd /Users/chenwei/claude/huiwei-system
# 手动更新 docs/database/schema.sql 加入新表和修改
git add backend/src/main/resources/db/migration/V2__permission_system.sql docs/database/schema.sql
git commit -m "feat: add multi-tenant + RBAC database migration"
```

---

### Task 2: 后端实体类（Tenant, Role, RolePermission, LoginLog）

**Files:**
- Create: `backend/src/main/java/com/huiwei/tenant/Tenant.java`
- Create: `backend/src/main/java/com/huiwei/role/Role.java`
- Create: `backend/src/main/java/com/huiwei/role/RolePermission.java`
- Create: `backend/src/main/java/com/huiwei/common/entity/LoginLog.java`
- Create: `backend/src/main/java/com/huiwei/tenant/TenantMapper.java`
- Create: `backend/src/main/java/com/huiwei/role/RoleMapper.java`
- Create: `backend/src/main/java/com/huiwei/role/RolePermissionMapper.java`
- Create: `backend/src/main/java/com/huiwei/common/mapper/LoginLogMapper.java`

- [ ] **Step 1: 创建 Tenant 实体和 Mapper**

```java
// Tenant.java
package com.huiwei.tenant;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 租户/公司实体 —— 映射到 {@code tenants} 表。
 */
@Data
@TableName("tenants")
public class Tenant {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 公司名称 */
    private String name;

    /** 联系人 */
    private String contactName;

    /** 联系电话 */
    private String contactPhone;

    /** 到期时间，NULL 表示永不过期 */
    private LocalDateTime expiredAt;

    /** 状态：1启用 0禁用 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
```

```java
// TenantMapper.java
package com.huiwei.tenant;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TenantMapper extends BaseMapper<Tenant> {
}
```

- [ ] **Step 2: 创建 Role, RolePermission 实体和 Mapper**

```java
// Role.java
package com.huiwei.role;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 角色实体 —— 映射到 {@code roles} 表。
 */
@Data
@TableName("roles")
public class Role {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属公司ID */
    private Long tenantId;

    /** 角色名称 */
    private String name;

    /** 角色描述 */
    private String description;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
```

```java
// RolePermission.java
package com.huiwei.role;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 角色权限明细实体 —— 映射到 {@code role_permissions} 表。
 */
@Data
@TableName("role_permissions")
public class RolePermission {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 角色ID */
    private Long roleId;

    /** 模块标识（如 inventory, leaders, orders） */
    private String module;

    /** 权限等级：r=只读 rw=读写 */
    private String permLevel;
}
```

```java
// RoleMapper.java
package com.huiwei.role;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RoleMapper extends BaseMapper<Role> {
}
```

```java
// RolePermissionMapper.java
package com.huiwei.role;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RolePermissionMapper extends BaseMapper<RolePermission> {
}
```

- [ ] **Step 3: 创建 LoginLog 实体和 Mapper**

```java
// LoginLog.java
package com.huiwei.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 登录日志实体 —— 映射到 {@code login_logs} 表。
 */
@Data
@TableName("login_logs")
public class LoginLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID（登录失败时可能为NULL） */
    private Long userId;

    /** 尝试登录的用户名 */
    private String username;

    /** 登录IP */
    private String ip;

    /** 结果：success/failed/expired/disabled */
    private String result;

    /** 附加信息 */
    private String message;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
```

```java
// LoginLogMapper.java
package com.huiwei.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huiwei.common.entity.LoginLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LoginLogMapper extends BaseMapper<LoginLog> {
}
```

- [ ] **Step 4: 编译验证**

```bash
cd backend && JAVA_HOME=/Users/chenwei/.local/jdk-21/Contents/Home M2_HOME=/Users/chenwei/.local/maven /Users/chenwei/.local/maven/bin/mvn compile -q
```

- [ ] **Step 5: 提交**

```bash
git add backend/src/main/java/com/huiwei/tenant/ backend/src/main/java/com/huiwei/role/ backend/src/main/java/com/huiwei/common/entity/LoginLog.java backend/src/main/java/com/huiwei/common/mapper/LoginLogMapper.java
git commit -m "feat: add Tenant, Role, RolePermission, LoginLog entities and mappers"
```

---

### Task 3: TenantContext + 权限模块枚举

**Files:**
- Create: `backend/src/main/java/com/huiwei/common/context/TenantContext.java`
- Create: `backend/src/main/java/com/huiwei/common/security/PermissionModule.java`

- [ ] **Step 1: 创建 TenantContext**

```java
// TenantContext.java
package com.huiwei.common.context;

/**
 * 租户上下文 —— 基于 ThreadLocal 的租户 ID 持有者。
 *
 * <p>在 {@link com.huiwei.common.security.JwtAuthenticationFilter} 中
 * 从 JWT 解析出 tenantId 后通过 {@link #set(Long)} 设置；
 * 请求结束后由过滤器调用 {@link #clear()} 清理，防止内存泄漏。
 *
 * <p>平台管理员（tenantId = null）时，MyBatis-Plus 租户插件会跳过过滤。
 */
public class TenantContext {

    private static final ThreadLocal<Long> HOLDER = new ThreadLocal<>();

    /** 设置当前请求的租户ID */
    public static void set(Long tenantId) {
        HOLDER.set(tenantId);
    }

    /** 获取当前请求的租户ID，平台管理员返回 null */
    public static Long get() {
        return HOLDER.get();
    }

    /** 清理 ThreadLocal，防止内存泄漏和线程池复用时的串值 */
    public static void clear() {
        HOLDER.remove();
    }
}
```

- [ ] **Step 2: 创建 PermissionModule 枚举**

```java
// PermissionModule.java
package com.huiwei.common.security;

import java.util.HashMap;
import java.util.Map;

/**
 * 权限模块枚举 —— 定义系统所有可配置权限的功能模块。
 *
 * <p>URL 路径前缀到模块标识的映射表，供 {@code PermissionInterceptor} 使用。
 */
public enum PermissionModule {

    DASHBOARD("dashboard"),
    INVENTORY("inventory"),
    LEADERS("leaders"),
    ORDERS("orders"),
    PRODUCTS("products"),
    PACKING("packing"),
    SHIPPING("shipping"),
    FINANCE("finance"),
    HISTORY("history"),
    AFTERSALES("aftersales"),
    DICT("dict");

    private final String module;

    PermissionModule(String module) { this.module = module; }

    public String getModule() { return module; }

    /** URL路径前段 → 模块标识 的映射 */
    private static final Map<String, String> PATH_MODULE_MAP = new HashMap<>();
    static {
        PATH_MODULE_MAP.put("/leaders", "leaders");
        PATH_MODULE_MAP.put("/products", "products");
        PATH_MODULE_MAP.put("/categories", "products"); // 分类归入商品模块
        PATH_MODULE_MAP.put("/inventory", "inventory");
        PATH_MODULE_MAP.put("/orders", "orders");
        PATH_MODULE_MAP.put("/packing", "packing");
        PATH_MODULE_MAP.put("/shipping", "shipping");
        PATH_MODULE_MAP.put("/finance", "finance");
        PATH_MODULE_MAP.put("/history", "history");
        PATH_MODULE_MAP.put("/aftersales", "aftersales");
        PATH_MODULE_MAP.put("/dict", "dict");
        PATH_MODULE_MAP.put("/dashboard", "dashboard");
    }

    /**
     * 根据请求 URI 路径解析对应的模块标识。
     *
     * @param uri 请求 URI（如 /api/v1/leaders）
     * @return 模块标识，未匹配到返回 null
     */
    public static String resolveModule(String uri) {
        for (Map.Entry<String, String> entry : PATH_MODULE_MAP.entrySet()) {
            if (uri.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }
}
```

- [ ] **Step 3: 编译验证**

```bash
cd backend && JAVA_HOME=/Users/chenwei/.local/jdk-21/Contents/Home M2_HOME=/Users/chenwei/.local/maven /Users/chenwei/.local/maven/bin/mvn compile -q
```

- [ ] **Step 4: 提交**

```bash
git add backend/src/main/java/com/huiwei/common/context/TenantContext.java backend/src/main/java/com/huiwei/common/security/PermissionModule.java
git commit -m "feat: add TenantContext (ThreadLocal) and PermissionModule enum"
```

---

### Task 4: JWT 扩展 + AuthService 改造 + LoginLog

**Files:**
- Modify: `backend/src/main/java/com/huiwei/common/security/JwtTokenProvider.java`
- Modify: `backend/src/main/java/com/huiwei/auth/AuthService.java`
- Modify: `backend/src/main/java/com/huiwei/auth/dto/LoginResponse.java`
- Create: `backend/src/main/java/com/huiwei/auth/dto/UserInfo.java`

- [ ] **Step 1: 扩展 JwtTokenProvider 生成方法 —— 增加 tenantId 和 roleId**

修改 `JwtTokenProvider.java` 中的 `generateToken` 方法签名和实现：

```java
// 新签名，替换原有 generateToken 方法
public String generateToken(Long userId, String username, String role, Long tenantId, Long roleId) {
    Date now = new Date();
    Date expiryDate = new Date(now.getTime() + expiration);
    return Jwts.builder()
            .subject(username)
            .claim("userId", userId)
            .claim("role", role)
            .claim("tenantId", tenantId)    // 新增
            .claim("roleId", roleId)         // 新增
            .issuedAt(now)
            .expiration(expiryDate)
            .signWith(key)
            .compact();
}
```

- [ ] **Step 2: 创建 UserInfo DTO**

```java
// UserInfo.java
package com.huiwei.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 登录成功后返回的用户信息。
 */
@Data
@AllArgsConstructor
public class UserInfo {
    private Long userId;
    private String username;
    private String realName;
    private String role;
    private Long tenantId;
    private Long roleId;
}
```

- [ ] **Step 3: 改造 LoginResponse**

修改 `LoginResponse.java`，新增 `tenantId`、`roleId`、`expiredAt` 字段，用 `UserInfo` 替代原有的 `realName`/`role`：

```java
// LoginResponse.java — 替换原有内容
package com.huiwei.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 登录响应 DTO —— 登录成功后返回给客户端的数据。
 */
@Data
@AllArgsConstructor
public class LoginResponse {

    /** JWT 访问令牌 */
    private String token;

    /** 用户信息 */
    private UserInfo user;

    /** 到期提醒（NULL表示未到期或永不到期） */
    private String expiryWarning;
}
```

- [ ] **Step 4: 改造 AuthService —— 增加公司/个人到期校验 + 登录日志**

修改 `AuthService.java`，在构造函数中注入 `TenantMapper`、`LoginLogMapper`，改造 login 方法：

```java
// AuthService.java — 替换 imports 和构造函数
import com.huiwei.auth.dto.UserInfo;
import com.huiwei.common.entity.LoginLog;
import com.huiwei.common.mapper.LoginLogMapper;
import com.huiwei.tenant.TenantMapper;
import com.huiwei.tenant.Tenant;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class AuthService {

    private final UserMapper userMapper;
    private final TenantMapper tenantMapper;
    private final LoginLogMapper loginLogMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final HttpServletRequest request;  // 新增：获取IP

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
     * 用户登录 —— 校验用户名、密码、公司状态、个人状态，成功则签发 JWT Token。
     */
    public LoginResponse login(LoginRequest request) {
        String clientIp = getClientIp();
        // 1. 查询用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));

        if (user == null) {
            logLogin(null, request.getUsername(), clientIp, "failed", "用户名或密码错误");
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            logLogin(user.getId(), request.getUsername(), clientIp, "disabled", "账号已被禁用");
            throw new BusinessException("账号已被禁用");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            logLogin(user.getId(), request.getUsername(), clientIp, "failed", "用户名或密码错误");
            throw new BusinessException("用户名或密码错误");
        }

        // 2. 检查公司状态（非平台管理员需要检查）
        String expiryWarning = null;
        if (user.getTenantId() != null) {
            Tenant tenant = tenantMapper.selectById(user.getTenantId());
            if (tenant == null || tenant.getStatus() == 0) {
                logLogin(user.getId(), request.getUsername(), clientIp, "disabled", "所属公司已被禁用");
                throw new BusinessException("所属公司已被禁用");
            }
            if (tenant.getExpiredAt() != null && tenant.getExpiredAt().isBefore(LocalDateTime.now())) {
                logLogin(user.getId(), request.getUsername(), clientIp, "expired", "所属公司已到期");
                throw new BusinessException("所属公司已到期，请联系管理员");
            }
            // 到期提醒（7天内）
            if (tenant.getExpiredAt() != null) {
                long daysLeft = ChronoUnit.DAYS.between(LocalDateTime.now(), tenant.getExpiredAt());
                if (daysLeft >= 0 && daysLeft <= 7) {
                    expiryWarning = "贵公司账号将在 " + daysLeft + " 天后到期，请及时续费";
                }
            }
        }

        // 3. 检查个人到期
        if (user.getExpiredAt() != null && user.getExpiredAt().isBefore(LocalDateTime.now())) {
            logLogin(user.getId(), request.getUsername(), clientIp, "expired", "个人账号已到期");
            throw new BusinessException("个人账号已到期，请联系管理员");
        }
        if (user.getExpiredAt() != null && expiryWarning == null) {
            long daysLeft = ChronoUnit.DAYS.between(LocalDateTime.now(), user.getExpiredAt());
            if (daysLeft >= 0 && daysLeft <= 7) {
                expiryWarning = "您的账号将在 " + daysLeft + " 天后到期，请及时续费";
            }
        }

        // 4. 登录成功
        logLogin(user.getId(), request.getUsername(), clientIp, "success", null);
        String token = jwtTokenProvider.generateToken(
                user.getId(), user.getUsername(), user.getRole(), user.getTenantId(), user.getRoleId());
        UserInfo userInfo = new UserInfo(user.getId(), user.getUsername(), user.getRealName(),
                user.getRole(), user.getTenantId(), user.getRoleId());
        return new LoginResponse(token, userInfo, expiryWarning);
    }

    /** 记录登录日志 */
    private void logLogin(Long userId, String username, String ip, String result, String message) {
        LoginLog log = new LoginLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setIp(ip);
        log.setResult(result);
        log.setMessage(message);
        loginLogMapper.insert(log);
    }

    /** 获取客户端IP */
    private String getClientIp() {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isEmpty()) {
            return xff.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
```

- [ ] **Step 5: 编译验证**

```bash
cd backend && JAVA_HOME=/Users/chenwei/.local/jdk-21/Contents/Home M2_HOME=/Users/chenwei/.local/maven /Users/chenwei/.local/maven/bin/mvn compile -q
```

- [ ] **Step 6: 提交**

```bash
git add backend/src/main/java/com/huiwei/common/security/JwtTokenProvider.java backend/src/main/java/com/huiwei/auth/AuthService.java backend/src/main/java/com/huiwei/auth/dto/LoginResponse.java backend/src/main/java/com/huiwei/auth/dto/UserInfo.java
git commit -m "feat: extend JWT claims with tenantId/roleId, add tenant/user expiry check, add login logging"
```

---

### Task 5: JwtAuthenticationFilter 改造 + SecurityConfig 改造

**Files:**
- Modify: `backend/src/main/java/com/huiwei/common/security/JwtAuthenticationFilter.java`
- Modify: `backend/src/main/java/com/huiwei/common/config/SecurityConfig.java`
- Modify: `backend/src/main/java/com/huiwei/common/config/WebMvcConfig.java`
- Create: `backend/src/main/java/com/huiwei/common/security/PermissionInterceptor.java`

- [ ] **Step 1: 改造 JwtAuthenticationFilter —— 注入 TenantContext 和权限信息**

```java
// JwtAuthenticationFilter.java — doFilterInternal 方法替换（其余不变）
@Override
protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                FilterChain filterChain) throws ServletException, IOException {
    String token = extractToken(request);
    if (token != null && jwtTokenProvider.validateToken(token)) {
        var claims = jwtTokenProvider.parseToken(token);
        // 提取 tenantId，设置到 ThreadLocal
        Object tid = claims.get("tenantId");
        if (tid != null) {
            TenantContext.set(((Number) tid).longValue());
        }
        // 构建认证令牌，权限列表从 JWT claims 取 role
        String role = claims.get("role", String.class);
        var auth = new UsernamePasswordAuthenticationToken(
                claims.getSubject(), null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
    try {
        filterChain.doFilter(request, response);
    } finally {
        // 请求结束后必须清理 ThreadLocal，防止内存泄漏
        TenantContext.clear();
    }
}
```

在文件顶部添加 import:
```java
import com.huiwei.common.context.TenantContext;
```

- [ ] **Step 2: 创建 PermissionInterceptor**

```java
// PermissionInterceptor.java
package com.huiwei.common.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.huiwei.common.mapper.UserMapper;
import com.huiwei.common.entity.User;
import com.huiwei.role.RolePermission;
import com.huiwei.role.RolePermissionMapper;
import com.huiwei.common.context.TenantContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 权限拦截器 —— 在请求到达 Controller 之前验证用户是否有访问该模块的权限。
 *
 * <p>拦截逻辑：
 * <ol>
 *   <li>根据 URL 解析目标模块</li>
 *   <li>如果 URL 不在模块映射中（如 /auth/login），直接放行</li>
 *   <li>从 JWT 中获取当前用户的 roleId，查询角色权限</li>
 *   <li>根据 HTTP 方法和权限等级判断是否放行</li>
 * </ol>
 */
@Component
public class PermissionInterceptor implements HandlerInterceptor {

    private final UserMapper userMapper;
    private final RolePermissionMapper rolePermissionMapper;

    public PermissionInterceptor(UserMapper userMapper, RolePermissionMapper rolePermissionMapper) {
        this.userMapper = userMapper;
        this.rolePermissionMapper = rolePermissionMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        // 1. 解析模块
        String module = PermissionModule.resolveModule(request.getRequestURI());
        if (module == null) {
            return true; // 不在权限管控范围内，放行
        }

        // 2. 白名单路径：管理类接口（/api/v1/tenants、/api/v1/users、/api/v1/roles）
        //    由各自的 Controller/Service 判断平台管理员权限，此处放行
        String uri = request.getRequestURI();
        if (uri.startsWith("/api/v1/tenants") || uri.startsWith("/api/v1/users") || uri.startsWith("/api/v1/roles")) {
            return true;
        }

        // 3. 获取当前用户
        String username = request.getUserPrincipal() != null ? request.getUserPrincipal().getName() : null;
        if (username == null) {
            response.sendError(401, "未认证");
            return false;
        }

        // 4. 平台管理员（role=admin）直接放行
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user != null && "admin".equals(user.getRole())) {
            return true;
        }

        // 5. 查询角色权限
        if (user == null || user.getRoleId() == null) {
            response.sendError(403, "未分配角色");
            return false;
        }
        List<RolePermission> perms = rolePermissionMapper.selectList(
                new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, user.getRoleId()));
        // 找到当前模块的权限
        String permLevel = perms.stream()
                .filter(p -> p.getModule().equals(module))
                .map(RolePermission::getPermLevel)
                .findFirst().orElse(null);

        if (permLevel == null) {
            response.sendError(403, "无权限访问该模块");
            return false;
        }

        // 6. 判断 HTTP 方法对应的权限级别
        String method = request.getMethod();
        if ("GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method) || "OPTIONS".equalsIgnoreCase(method)) {
            // 读操作：r 或 rw 都可以
            if (!"r".equals(permLevel) && !"rw".equals(permLevel)) {
                response.sendError(403, "无权限访问该模块");
                return false;
            }
        } else {
            // 写操作：必须是 rw
            if (!"rw".equals(permLevel)) {
                response.sendError(403, "该模块仅支持只读访问");
                return false;
            }
        }

        return true;
    }
}
```

- [ ] **Step 3: 改造 SecurityConfig —— 放行管理类 API + 白名单**

```java
// SecurityConfig.java — authorizeHttpRequests 部分替换
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/api/v1/auth/login").permitAll()
    .requestMatchers("/error").permitAll()
    .requestMatchers("/doc.html", "/webjars/**", "/v3/api-docs/**").permitAll()
    .anyRequest().authenticated()
)
```

- [ ] **Step 4: 注册 PermissionInterceptor 到 WebMvcConfig**

```java
// WebMvcConfig.java — 完整替换
package com.huiwei.common.config;

import com.huiwei.common.security.PermissionInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 配置 —— 注册权限拦截器。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final PermissionInterceptor permissionInterceptor;

    public WebMvcConfig(PermissionInterceptor permissionInterceptor) {
        this.permissionInterceptor = permissionInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(permissionInterceptor)
                .addPathPatterns("/api/v1/**")         // 拦截所有 API
                .excludePathPatterns("/api/v1/auth/**"); // 排除认证接口
    }
}
```

- [ ] **Step 5: 编译验证**

```bash
cd backend && JAVA_HOME=/Users/chenwei/.local/jdk-21/Contents/Home M2_HOME=/Users/chenwei/.local/maven /Users/chenwei/.local/maven/bin/mvn compile -q
```

- [ ] **Step 6: 提交**

```bash
git add backend/src/main/java/com/huiwei/common/security/JwtAuthenticationFilter.java backend/src/main/java/com/huiwei/common/security/PermissionInterceptor.java backend/src/main/java/com/huiwei/common/config/SecurityConfig.java backend/src/main/java/com/huiwei/common/config/WebMvcConfig.java
git commit -m "feat: inject TenantContext in JWT filter, add PermissionInterceptor"
```

---

### Task 6: MyBatis-Plus 租户插件

**Files:**
- Create: `backend/src/main/java/com/huiwei/common/config/TenantLineHandler.java`
- Modify: `backend/src/main/java/com/huiwei/common/config/MyBatisPlusConfig.java`

- [ ] **Step 1: 创建 TenantLineHandler**

```java
// TenantLineHandler.java
package com.huiwei.common.config;

import com.huiwei.common.context.TenantContext;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import net.sf.jsqlparser.expression.NullValue;

import java.util.Set;

/**
 * MyBatis-Plus 多租户行级处理器 —— 在所有 SQL 中自动追加 WHERE tenant_id = ?。
 *
 * <p>平台管理员（tenantId = null）时返回 null，租户插件会跳过过滤。
 * <p>忽略表集合中的表不参与租户隔离（如 tenants、sys_dict、登录日志等全局共享表）。
 */
public class TenantLineHandler implements com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler {

    /** 不进行租户隔离的表名集合 */
    private static final Set<String> IGNORE_TABLES = Set.of(
            "tenants", "users", "roles", "role_permissions", "login_logs",
            "sys_dict", "operation_logs"
    );

    @Override
    public Expression getTenantId() {
        Long tenantId = TenantContext.get();
        if (tenantId == null) {
            return null; // 平台管理员不过滤
        }
        return new LongValue(tenantId);
    }

    @Override
    public String getTenantIdColumn() {
        return "tenant_id";
    }

    @Override
    public boolean ignoreTable(String tableName) {
        return IGNORE_TABLES.contains(tableName);
    }
}
```

- [ ] **Step 2: 在 MyBatisPlusConfig 中注册租户插件**

```java
// MyBatisPlusConfig.java — 完整替换
package com.huiwei.common.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 配置类 —— 注册分页插件和多租户插件。
 *
 * <p>插件顺序：多租户插件在先，分页插件在后。
 */
@Configuration
public class MyBatisPlusConfig {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 1. 多租户插件：自动注入 WHERE tenant_id = ?
        interceptor.addInnerInterceptor(new TenantLineInnerInterceptor(new TenantLineHandler()));
        // 2. 分页插件：自动生成 MySQL LIMIT 子句
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}
```

- [ ] **Step 3: 编译验证**

```bash
cd backend && JAVA_HOME=/Users/chenwei/.local/jdk-21/Contents/Home M2_HOME=/Users/chenwei/.local/maven /Users/chenwei/.local/maven/bin/mvn compile -q
```

- [ ] **Step 4: 提交**

```bash
git add backend/src/main/java/com/huiwei/common/config/TenantLineHandler.java backend/src/main/java/com/huiwei/common/config/MyBatisPlusConfig.java
git commit -m "feat: register MyBatis-Plus multi-tenant plugin with TenantLineHandler"
```

---

### Task 7: 修改 User 实体 + 所有业务 Entity 添加 tenantId 字段

**Files:**
- Modify: `backend/src/main/java/com/huiwei/common/entity/User.java`
- Modify: `backend/src/main/java/com/huiwei/leader/Leader.java`
- Modify: `backend/src/main/java/com/huiwei/product/Product.java`
- Modify: `backend/src/main/java/com/huiwei/product/Category.java`
- Modify: 其他 14 个业务 Entity 类（inventory, orders, confirmed_orders, deferred_orders, delivery_routes, delivery_route_points, dispatch_history, vehicles, finance_records, delivery_fee_records, after_sales_records, archive_records, order_batches, inventory_deduct_detail）

- [ ] **Step 1: 修改 User.java —— 新增 tenantId, roleId, expiredAt，删除 permissions**

```java
// User.java — 在原有字段基础上新增以下字段，删除 private String permissions 行

/** 所属公司ID，平台管理员为NULL */
private Long tenantId;

/** 角色ID */
private Long roleId;

/** 个人到期时间，NULL表示永不过期 */
private LocalDateTime expiredAt;
```

- [ ] **Step 2: 修改 Leader.java —— 新增 tenantId**

```java
// 在 Leader.java 中新增字段
/** 数据所属公司ID */
private Long tenantId;
```

- [ ] **Step 3: 修改 Product.java 和 Category.java —— 新增 tenantId**

在 `Product.java` 和 `Category.java` 中各新增：
```java
/** 数据所属公司ID */
private Long tenantId;
```

- [ ] **Step 4: 修改其余 14 个业务 Entity**

查找并修改以下路径的文件，每个新增 `private Long tenantId;`：

```bash
find backend/src/main/java -name "*.java" -path "*/entity/*" -o -name "*.java" -path "*/leader/*" -o -name "*.java" -path "*/product/*" -o -name "*.java" -path "*/order/*" -o -name "*.java" -path "*/inventory/*" -o -name "*.java" -path "*/shipping/*" -o -name "*.java" -path "*/finance/*"
```

对于不在 `common/entity/` 包下的业务实体（如 Leader.java、Product.java），直接在类中添加：
```java
private Long tenantId;
```

对于在子包中的实体类（如 `com.huiwei.inventory.entity.Inventory` 等），同样各新增：
```java
private Long tenantId;
```

- [ ] **Step 5: 编译验证**

```bash
cd backend && JAVA_HOME=/Users/chenwei/.local/jdk-21/Contents/Home M2_HOME=/Users/chenwei/.local/maven /Users/chenwei/.local/maven/bin/mvn compile -q
```

- [ ] **Step 6: 提交**

```bash
git add backend/src/main/java/com/huiwei/
git commit -m "feat: add tenantId field to User and all business entities"
```

---

### Task 8: 租户管理 CRUD（TenantController + TenantService）

**Files:**
- Create: `backend/src/main/java/com/huiwei/tenant/TenantController.java`
- Create: `backend/src/main/java/com/huiwei/tenant/TenantService.java`
- Create: `backend/src/main/java/com/huiwei/tenant/dto/TenantCreateRequest.java`

- [ ] **Step 1: 创建 TenantCreateRequest DTO**

```java
// dto/TenantCreateRequest.java
package com.huiwei.tenant.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 创建租户请求 —— 同时创建公司和默认管理员。
 */
@Data
public class TenantCreateRequest {

    @NotBlank(message = "公司名称不能为空")
    private String name;

    private String contactName;
    private String contactPhone;
    private LocalDateTime expiredAt;

    @NotBlank(message = "管理员用户名不能为空")
    private String adminUsername;

    @NotBlank(message = "管理员密码不能为空")
    private String adminPassword;

    @NotBlank(message = "管理员姓名不能为空")
    private String adminRealName;
}
```

- [ ] **Step 2: 创建 TenantService**

```java
// TenantService.java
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
 * 租户业务服务 —— 封装租户的增删改查和创建流程。
 *
 * <p>创建租户时会同步创建：
 * <ol>
 *   <li>一个默认管理员角色（所有模块读写）</li>
 *   <li>一个公司管理员账号</li>
 * </ol>
 */
@Service
public class TenantService {

    private final TenantMapper tenantMapper;
    private final RoleMapper roleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    /** 所有模块标识列表 */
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

    /** 分页查询租户列表 */
    public IPage<Tenant> page(int page, int size, String keyword) {
        LambdaQueryWrapper<Tenant> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Tenant::getName, keyword);
        }
        wrapper.orderByDesc(Tenant::getCreatedAt);
        return tenantMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /** 查询单个租户 */
    public Tenant getById(Long id) {
        return tenantMapper.selectById(id);
    }

    /**
     * 创建租户及默认管理员。
     * 事务保证：租户、角色、权限、管理员四条 insert 要么全成功，要么全回滚。
     */
    @Transactional
    public Tenant create(TenantCreateRequest req) {
        // 1. 创建租户
        Tenant tenant = new Tenant();
        tenant.setName(req.getName());
        tenant.setContactName(req.getContactName());
        tenant.setContactPhone(req.getContactPhone());
        tenant.setExpiredAt(req.getExpiredAt());
        tenant.setStatus(1);
        tenantMapper.insert(tenant);

        // 2. 创建默认管理员角色
        Role role = new Role();
        role.setTenantId(tenant.getId());
        role.setName("管理员");
        role.setDescription("默认管理员角色，拥有所有模块权限");
        roleMapper.insert(role);

        // 3. 给角色分配所有模块读写权限
        for (String module : ALL_MODULES) {
            RolePermission rp = new RolePermission();
            rp.setRoleId(role.getId());
            rp.setModule(module);
            rp.setPermLevel("rw");
            rolePermissionMapper.insert(rp);
        }

        // 4. 创建公司管理员账号
        User admin = new User();
        admin.setUsername(req.getAdminUsername());
        admin.setPasswordHash(passwordEncoder.encode(req.getAdminPassword()));
        admin.setRealName(req.getAdminRealName());
        admin.setRole("tenant_admin");
        admin.setTenantId(tenant.getId());
        admin.setRoleId(role.getId());
        admin.setStatus(1);
        userMapper.insert(admin);

        return tenant;
    }

    /** 更新租户信息（名称、联系人、到期时间等） */
    public Tenant update(Long id, Tenant data) {
        Tenant tenant = tenantMapper.selectById(id);
        if (tenant == null) throw new BusinessException("公司不存在");
        data.setId(id);
        tenantMapper.updateById(data);
        return tenantMapper.selectById(id);
    }

    /** 删除租户及其关联数据 */
    @Transactional
    public void delete(Long id) {
        // 删除关联的用户
        List<User> users = userMapper.selectList(
                new LambdaQueryWrapper<User>().eq(User::getTenantId, id));
        for (User u : users) {
            userMapper.deleteById(u.getId());
        }
        // 删除关联的角色和权限
        List<Role> roles = roleMapper.selectList(
                new LambdaQueryWrapper<Role>().eq(Role::getTenantId, id));
        for (Role r : roles) {
            rolePermissionMapper.delete(
                    new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, r.getId()));
            roleMapper.deleteById(r.getId());
        }
        tenantMapper.deleteById(id);
    }
}
```

- [ ] **Step 3: 创建 TenantController**

```java
// TenantController.java
package com.huiwei.tenant;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.huiwei.common.dto.ApiResponse;
import com.huiwei.tenant.dto.TenantCreateRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 租户管理 REST API 控制器 —— 仅平台管理员可访问。
 *
 * <p>路径前缀：/api/v1/tenants
 */
@RestController
@RequestMapping("/api/v1/tenants")
public class TenantController {

    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    /** 分页查询租户列表 */
    @GetMapping
    public ApiResponse<IPage<Tenant>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword) {
        return ApiResponse.success(tenantService.page(page, size, keyword));
    }

    /** 查询单个租户 */
    @GetMapping("/{id}")
    public ApiResponse<Tenant> get(@PathVariable Long id) {
        return ApiResponse.success(tenantService.getById(id));
    }

    /** 创建租户（含默认管理员角色和管理员账号） */
    @PostMapping
    public ApiResponse<Tenant> create(@Valid @RequestBody TenantCreateRequest req) {
        return ApiResponse.success(tenantService.create(req));
    }

    /** 更新租户 */
    @PutMapping("/{id}")
    public ApiResponse<Tenant> update(@PathVariable Long id, @RequestBody Tenant data) {
        return ApiResponse.success(tenantService.update(id, data));
    }

    /** 删除租户 */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        tenantService.delete(id);
        return ApiResponse.success();
    }
}
```

- [ ] **Step 4: 编译验证**

```bash
cd backend && JAVA_HOME=/Users/chenwei/.local/jdk-21/Contents/Home M2_HOME=/Users/chenwei/.local/maven /Users/chenwei/.local/maven/bin/mvn compile -q
```

- [ ] **Step 5: 提交**

```bash
git add backend/src/main/java/com/huiwei/tenant/
git commit -m "feat: add tenant CRUD with auto-created admin role and account"
```

---

### Task 9: 角色管理 CRUD（RoleController + RoleService）

**Files:**
- Create: `backend/src/main/java/com/huiwei/role/RoleService.java`
- Create: `backend/src/main/java/com/huiwei/role/RoleController.java`
- Create: `backend/src/main/java/com/huiwei/role/dto/RoleSaveRequest.java`

- [ ] **Step 1: 创建 RoleSaveRequest DTO**

```java
// dto/RoleSaveRequest.java
package com.huiwei.role.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

/**
 * 角色保存请求 —— 包含角色基本信息和权限列表。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleSaveRequest {

    @NotBlank(message = "角色名称不能为空")
    private String name;

    private String description;

    /**
     * 模块权限列表，每个元素格式："module:level"
     * 如 ["inventory:rw", "products:r"]
     */
    private List<String> permissions;
}
```

- [ ] **Step 2: 创建 RoleService**

```java
// RoleService.java
package com.huiwei.role;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.huiwei.common.context.TenantContext;
import com.huiwei.common.entity.User;
import com.huiwei.common.exception.BusinessException;
import com.huiwei.common.mapper.UserMapper;
import com.huiwei.role.dto.RoleSaveRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色业务服务 —— 封装角色的增删改查及权限管理。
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

    /** 查询当前租户的所有角色（含权限明细） */
    public List<Role> listByTenant() {
        Long tenantId = TenantContext.get();
        return roleMapper.selectList(
                new LambdaQueryWrapper<Role>().eq(Role::getTenantId, tenantId));
    }

    /** 查询角色详情 + 权限列表 */
    public Role getById(Long id) {
        return roleMapper.selectById(id);
    }

    /** 查询角色的权限明细列表 */
    public List<RolePermission> getPermissions(Long roleId) {
        return rolePermissionMapper.selectList(
                new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, roleId));
    }

    /** 创建角色 + 权限 */
    @Transactional
    public Role create(RoleSaveRequest req) {
        Long tenantId = TenantContext.get();
        Role role = new Role();
        role.setTenantId(tenantId);
        role.setName(req.getName());
        role.setDescription(req.getDescription());
        roleMapper.insert(role);

        savePermissions(role.getId(), req.getPermissions());
        return role;
    }

    /** 更新角色 + 权限 */
    @Transactional
    public Role update(Long id, RoleSaveRequest req) {
        Role role = roleMapper.selectById(id);
        if (role == null) throw new BusinessException("角色不存在");

        role.setName(req.getName());
        role.setDescription(req.getDescription());
        roleMapper.updateById(role);

        // 先删除旧权限，再插入新权限
        rolePermissionMapper.delete(
                new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, id));
        savePermissions(id, req.getPermissions());
        return role;
    }

    /** 删除角色 */
    @Transactional
    public void delete(Long id) {
        // 检查是否还有用户使用此角色
        long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getRoleId, id));
        if (count > 0) {
            throw new BusinessException("该角色下还有 " + count + " 个用户，请先移除用户");
        }
        rolePermissionMapper.delete(
                new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, id));
        roleMapper.deleteById(id);
    }

    /** 保存权限明细 */
    private void savePermissions(Long roleId, List<String> permissions) {
        if (permissions == null || permissions.isEmpty()) return;
        for (String perm : permissions) {
            String[] parts = perm.split(":");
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
```

- [ ] **Step 3: 创建 RoleController**

```java
// RoleController.java
package com.huiwei.role;

import com.huiwei.common.dto.ApiResponse;
import com.huiwei.role.dto.RoleSaveRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 角色管理 REST API 控制器。
 *
 * <p>路径前缀：/api/v1/roles
 */
@RestController
@RequestMapping("/api/v1/roles")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    /** 查询当前租户所有角色 */
    @GetMapping
    public ApiResponse<List<Role>> list() {
        return ApiResponse.success(roleService.listByTenant());
    }

    /** 查询角色详情（含权限） */
    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> get(@PathVariable Long id) {
        Role role = roleService.getById(id);
        List<RolePermission> perms = roleService.getPermissions(id);
        Map<String, Object> result = new HashMap<>();
        result.put("role", role);
        result.put("permissions", perms);
        return ApiResponse.success(result);
    }

    /** 创建角色 */
    @PostMapping
    public ApiResponse<Role> create(@Valid @RequestBody RoleSaveRequest req) {
        return ApiResponse.success(roleService.create(req));
    }

    /** 更新角色 */
    @PutMapping("/{id}")
    public ApiResponse<Role> update(@PathVariable Long id, @Valid @RequestBody RoleSaveRequest req) {
        return ApiResponse.success(roleService.update(id, req));
    }

    /** 删除角色 */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return ApiResponse.success();
    }
}
```

- [ ] **Step 4: 编译验证**

```bash
cd backend && JAVA_HOME=/Users/chenwei/.local/jdk-21/Contents/Home M2_HOME=/Users/chenwei/.local/maven /Users/chenwei/.local/maven/bin/mvn compile -q
```

- [ ] **Step 5: 提交**

```bash
git add backend/src/main/java/com/huiwei/role/
git commit -m "feat: add role CRUD with permission management"
```

---

### Task 10: 用户管理 CRUD（UserController + UserService）

**Files:**
- Create: `backend/src/main/java/com/huiwei/user/UserController.java`
- Create: `backend/src/main/java/com/huiwei/user/UserService.java`
- Create: `backend/src/main/java/com/huiwei/user/dto/UserSaveRequest.java`

- [ ] **Step 1: 创建 UserSaveRequest DTO**

```java
// dto/UserSaveRequest.java
package com.huiwei.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户保存请求 —— 创建/编辑用户。
 */
@Data
public class UserSaveRequest {

    @NotBlank(message = "用户名不能为空")
    private String username;

    private String password; // 编辑时可不传密码

    @NotBlank(message = "姓名不能为空")
    private String realName;

    private Long tenantId;   // 平台管理员指定；公司管理员自动取当前租户

    @NotBlank(message = "角色不能为空")
    private String role;

    private Long roleId;
    private Integer status;
    private LocalDateTime expiredAt;
}
```

- [ ] **Step 2: 创建 UserService**

```java
// UserService.java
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
 * 用户业务服务 —— 封装用户的增删改查。
 *
 * <p>权限控制：
 * <ul>
 *   <li>平台管理员（role=admin）：可查看/管理所有用户</li>
 *   <li>公司管理员（role=tenant_admin）：只能查看/管理自己公司的用户</li>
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

    /** 分页查询用户列表（删除password_hash字段，不返回给前端） */
    public IPage<User> page(int pageNum, int size, String keyword, Long tenantId, boolean isPlatformAdmin) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(User::getUsername, keyword).or().like(User::getRealName, keyword));
        }
        if (!isPlatformAdmin) {
            // 公司管理员只能看自己公司的用户
            wrapper.eq(User::getTenantId, TenantContext.get());
        } else if (tenantId != null) {
            wrapper.eq(User::getTenantId, tenantId);
        }
        wrapper.orderByDesc(User::getCreatedAt);
        return userMapper.selectPage(new Page<>(pageNum, size), wrapper);
    }

    /** 获取单个用户 */
    public User getById(Long id) {
        return userMapper.selectById(id);
    }

    /** 创建用户 */
    @Transactional
    public User create(UserSaveRequest req, boolean isPlatformAdmin) {
        // 检查用户名唯一性
        if (userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, req.getUsername())) > 0) {
            throw new BusinessException("用户名已存在");
        }

        User user = new User();
        user.setUsername(req.getUsername());
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setRealName(req.getRealName());
        user.setRole(req.getRole());
        user.setStatus(req.getStatus() != null ? req.getStatus() : 1);
        user.setExpiredAt(req.getExpiredAt());

        if (isPlatformAdmin && req.getTenantId() != null) {
            user.setTenantId(req.getTenantId());
        } else {
            user.setTenantId(TenantContext.get());
        }
        user.setRoleId(req.getRoleId());

        userMapper.insert(user);
        return user;
    }

    /** 更新用户 */
    @Transactional
    public User update(Long id, UserSaveRequest req) {
        User user = userMapper.selectById(id);
        if (user == null) throw new BusinessException("用户不存在");

        user.setRealName(req.getRealName());
        user.setRole(req.getRole());
        user.setRoleId(req.getRoleId());
        user.setStatus(req.getStatus());
        user.setExpiredAt(req.getExpiredAt());

        if (StringUtils.hasText(req.getPassword())) {
            user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        }

        userMapper.updateById(user);
        return userMapper.selectById(id);
    }

    /** 删除用户（不能删除自己或admin） */
    @Transactional
    public void delete(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) throw new BusinessException("用户不存在");
        if ("admin".equals(user.getRole())) throw new BusinessException("不能删除平台管理员");
        userMapper.deleteById(id);
    }
}
```

- [ ] **Step 3: 创建 UserController**

```java
// UserController.java
package com.huiwei.user;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.huiwei.common.dto.ApiResponse;
import com.huiwei.common.entity.User;
import com.huiwei.common.mapper.UserMapper;
import com.huiwei.user.dto.UserSaveRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

/**
 * 用户管理 REST API 控制器。
 *
 * <p>路径前缀：/api/v1/users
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

    /** 判断当前用户是否为平台管理员 */
    private boolean isPlatformAdmin(Principal principal) {
        if (principal == null) return false;
        User user = userMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                        .eq(User::getUsername, principal.getName()));
        return user != null && "admin".equals(user.getRole());
    }

    /** 分页查询用户列表 */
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

    /** 查询单个用户 */
    @GetMapping("/{id}")
    public ApiResponse<User> get(@PathVariable Long id) {
        return ApiResponse.success(userService.getById(id));
    }

    /** 创建用户 */
    @PostMapping
    public ApiResponse<User> create(@Valid @RequestBody UserSaveRequest req, Principal principal) {
        return ApiResponse.success(userService.create(req, isPlatformAdmin(principal)));
    }

    /** 更新用户 */
    @PutMapping("/{id}")
    public ApiResponse<User> update(@PathVariable Long id, @Valid @RequestBody UserSaveRequest req) {
        return ApiResponse.success(userService.update(id, req));
    }

    /** 删除用户 */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return ApiResponse.success();
    }
}
```

- [ ] **Step 4: 编译验证**

```bash
cd backend && JAVA_HOME=/Users/chenwei/.local/jdk-21/Contents/Home M2_HOME=/Users/chenwei/.local/maven /Users/chenwei/.local/maven/bin/mvn compile -q
```

- [ ] **Step 5: 提交**

```bash
git add backend/src/main/java/com/huiwei/user/
git commit -m "feat: add user management CRUD with role-based access control"
```

---

### Task 11: 定时任务 —— 到期自动禁用 + 提醒

**Files:**
- Create: `backend/src/main/java/com/huiwei/common/scheduler/ExpiryCheckScheduler.java`

- [ ] **Step 1: 创建到期检查定时任务**

```java
// ExpiryCheckScheduler.java
package com.huiwei.common.scheduler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.huiwei.common.entity.User;
import com.huiwei.common.mapper.UserMapper;
import com.huiwei.tenant.Tenant;
import com.huiwei.tenant.TenantMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 到期检查定时任务 —— 每天凌晨2点执行。
 *
 * <ol>
 *   <li>扫描已到期的公司，自动禁用（status = 0）</li>
 *   <li>扫描已到期的用户，自动禁用</li>
 * </ol>
 */
@Component
@EnableScheduling
public class ExpiryCheckScheduler {

    private static final Logger log = LoggerFactory.getLogger(ExpiryCheckScheduler.class);

    private final TenantMapper tenantMapper;
    private final UserMapper userMapper;

    public ExpiryCheckScheduler(TenantMapper tenantMapper, UserMapper userMapper) {
        this.tenantMapper = tenantMapper;
        this.userMapper = userMapper;
    }

    /** 每天凌晨2:00:00执行 */
    @Scheduled(cron = "0 0 2 * * ?")
    public void checkExpired() {
        LocalDateTime now = LocalDateTime.now();
        log.info("到期检查任务开始...");

        // 1. 禁用到期公司
        int tenantCount = tenantMapper.update(null,
                new LambdaUpdateWrapper<Tenant>()
                        .lt(Tenant::getExpiredAt, now)
                        .eq(Tenant::getStatus, 1)
                        .set(Tenant::getStatus, 0));
        if (tenantCount > 0) {
            log.info("已禁用 {} 个到期公司", tenantCount);
        }

        // 2. 禁用到期用户
        int userCount = userMapper.update(null,
                new LambdaUpdateWrapper<User>()
                        .lt(User::getExpiredAt, now)
                        .eq(User::getStatus, 1)
                        .set(User::getStatus, 0));
        if (userCount > 0) {
            log.info("已禁用 {} 个到期用户", userCount);
        }

        log.info("到期检查任务完成");
    }
}
```

- [ ] **Step 2: 选择 Application 主类添加 @EnableScheduling（如果主类中不存在）**

读取 `HuiweiApplication.java`，确认是否有 `@EnableScheduling` 注解，没有则添加。

- [ ] **Step 3: 编译验证**

```bash
cd backend && JAVA_HOME=/Users/chenwei/.local/jdk-21/Contents/Home M2_HOME=/Users/chenwei/.local/maven /Users/chenwei/.local/maven/bin/mvn compile -q
```

- [ ] **Step 4: 提交**

```bash
git add backend/src/main/java/com/huiwei/common/scheduler/ExpiryCheckScheduler.java
git commit -m "feat: add scheduled task for tenant/user expiry auto-disable"
```

---

### Task 12: 后端验证 —— 重启并测试 API

- [ ] **Step 1: 重启后端**

```bash
# 查找并停止旧进程
kill $(lsof -ti:8080) 2>/dev/null
# 重新启动
cd /Users/chenwei/claude/huiwei-system/backend && JAVA_HOME=/Users/chenwei/.local/jdk-21/Contents/Home M2_HOME=/Users/chenwei/.local/maven nohup /Users/chenwei/.local/maven/bin/mvn spring-boot:run -q > /tmp/huiwei.log 2>&1 &
```

- [ ] **Step 2: 等待启动完成后测试登录**

```bash
sleep 15
# 使用 admin 登录（平台管理员）
curl -s -X POST http://localhost:8080/api/v1/auth/login -H 'Content-Type: application/json' -d '{"username":"admin","password":"admin123"}' | python3 -m json.tool
```

- [ ] **Step 3: 测试租户隔离**

```bash
# 获取 admin token
ADMIN_TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login -H 'Content-Type: application/json' -d '{"username":"admin","password":"admin123"}' | python3 -c "import sys,json; print(json.load(sys.stdin)['data']['token'])")

# admin 可以看到所有商品（租户插件跳过）
curl -s http://localhost:8080/api/v1/products?size=5 -H "Authorization: Bearer $ADMIN_TOKEN" | python3 -m json.tool

# 使用 tenant_admin 登录
TENANT_TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login -H 'Content-Type: application/json' -d '{"username":"tenant_admin","password":"admin123"}' | python3 -c "import sys,json; print(json.load(sys.stdin)['data']['token'])")

# tenant_admin 只能看到自己公司的商品（tenant_id=1）
curl -s http://localhost:8080/api/v1/products?size=5 -H "Authorization: Bearer $TENANT_TOKEN" | python3 -m json.tool
```

- [ ] **Step 5: 提交**

```bash
git commit -m "chore: verify backend multi-tenant and permission system works"
```

---

### Task 13: 前端 API 层 + Types

**Files:**
- Create: `frontend/src/api/tenant.ts`
- Create: `frontend/src/api/role.ts`
- Create: `frontend/src/api/user.ts`
- Create: `frontend/src/types/tenant.ts`
- Create: `frontend/src/types/role.ts`
- Create: `frontend/src/types/user.ts`

- [ ] **Step 1: 创建前端类型定义**

```typescript
// types/tenant.ts
/** 租户/公司 */
export interface Tenant {
  id?: number
  name: string
  contactName?: string
  contactPhone?: string
  expiredAt?: string  // ISO datetime
  status: number
  createdAt?: string
  updatedAt?: string
}
```

```typescript
// types/role.ts
/** 角色 */
export interface Role {
  id?: number
  tenantId?: number
  name: string
  description?: string
  createdAt?: string
  updatedAt?: string
}

/** 角色权限明细 */
export interface RolePermission {
  id?: number
  roleId: number
  module: string
  permLevel: 'r' | 'rw'
}

/** 角色保存请求（含权限） */
export interface RoleSaveRequest {
  name: string
  description?: string
  permissions: string[]  // "module:level" 格式
}
```

```typescript
// types/user.ts
/** 用户 */
export interface User {
  id?: number
  username: string
  realName?: string
  role: string
  tenantId?: number | null
  roleId?: number
  expiredAt?: string
  status: number
  createdAt?: string
  updatedAt?: string
}

/** 用户保存请求 */
export interface UserSaveRequest {
  username: string
  password?: string
  realName: string
  role: string
  tenantId?: number | null
  roleId?: number
  status?: number
  expiredAt?: string
}
```

- [ ] **Step 2: 创建前端 API 模块**

```typescript
// api/tenant.ts
import api from './index'
import type { Tenant } from '@/types/tenant'

export const tenantApi = {
  list(params: { page: number; size: number; keyword?: string }) {
    return api.get('/tenants', { params })
  },
  getById(id: number) {
    return api.get(`/tenants/${id}`)
  },
  create(data: any) {
    return api.post('/tenants', data)
  },
  update(id: number, data: Partial<Tenant>) {
    return api.put(`/tenants/${id}`, data)
  },
  delete(id: number) {
    return api.delete(`/tenants/${id}`)
  }
}
```

```typescript
// api/role.ts
import api from './index'
import type { Role, RoleSaveRequest } from '@/types/role'

export const roleApi = {
  list() {
    return api.get('/roles')
  },
  getById(id: number) {
    return api.get(`/roles/${id}`)
  },
  create(data: RoleSaveRequest) {
    return api.post('/roles', data)
  },
  update(id: number, data: RoleSaveRequest) {
    return api.put(`/roles/${id}`, data)
  },
  delete(id: number) {
    return api.delete(`/roles/${id}`)
  }
}
```

```typescript
// api/user.ts
import api from './index'
import type { UserSaveRequest } from '@/types/user'

export const userApi = {
  list(params: { page: number; size: number; keyword?: string; tenantId?: number }) {
    return api.get('/users', { params })
  },
  getById(id: number) {
    return api.get(`/users/${id}`)
  },
  create(data: UserSaveRequest) {
    return api.post('/users', data)
  },
  update(id: number, data: UserSaveRequest) {
    return api.put(`/users/${id}`, data)
  },
  delete(id: number) {
    return api.delete(`/users/${id}`)
  }
}
```

- [ ] **Step 3: 提交**

```bash
git add frontend/src/api/tenant.ts frontend/src/api/role.ts frontend/src/api/user.ts frontend/src/types/tenant.ts frontend/src/types/role.ts frontend/src/types/user.ts
git commit -m "feat: add frontend API layer and types for tenant/role/user management"
```

---

### Task 14: 前端 Stores

**Files:**
- Create: `frontend/src/stores/tenant.ts`
- Create: `frontend/src/stores/role.ts`
- Create: `frontend/src/stores/user.ts`

- [ ] **Step 1: 创建 tenant store**

```typescript
// stores/tenant.ts
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { tenantApi } from '@/api/tenant'
import type { Tenant } from '@/types/tenant'

export const useTenantStore = defineStore('tenant', () => {
  const tenants = ref<Tenant[]>([])
  const total = ref(0)
  const loading = ref(false)

  async function fetchTenants(params: { page: number; size: number; keyword?: string }) {
    loading.value = true
    try {
      const res = await tenantApi.list(params) as any
      tenants.value = res.records
      total.value = res.total
    } finally {
      loading.value = false
    }
  }

  async function save(data: any, id?: number) {
    if (id) {
      await tenantApi.update(id, data)
    } else {
      await tenantApi.create(data)
    }
  }

  async function remove(id: number) {
    await tenantApi.delete(id)
  }

  return { tenants, total, loading, fetchTenants, save, remove }
})
```

- [ ] **Step 2: 创建 role store**

```typescript
// stores/role.ts
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { roleApi } from '@/api/role'
import type { Role, RolePermission, RoleSaveRequest } from '@/types/role'

export const useRoleStore = defineStore('role', () => {
  const roles = ref<Role[]>([])
  const loading = ref(false)

  async function fetchRoles() {
    loading.value = true
    try {
      roles.value = await roleApi.list() as any
    } finally {
      loading.value = false
    }
  }

  async function getPermissions(roleId: number): Promise<RolePermission[]> {
    const res = await roleApi.getById(roleId) as any
    return res.permissions || []
  }

  async function save(data: RoleSaveRequest, id?: number) {
    if (id) {
      await roleApi.update(id, data)
    } else {
      await roleApi.create(data)
    }
  }

  async function remove(id: number) {
    await roleApi.delete(id)
  }

  return { roles, loading, fetchRoles, getPermissions, save, remove }
})
```

- [ ] **Step 3: 创建 user store**

```typescript
// stores/user.ts
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { userApi } from '@/api/user'
import type { User, UserSaveRequest } from '@/types/user'

export const useUserStore = defineStore('user', () => {
  const users = ref<User[]>([])
  const total = ref(0)
  const loading = ref(false)

  async function fetchUsers(params: { page: number; size: number; keyword?: string; tenantId?: number }) {
    loading.value = true
    try {
      const res = await userApi.list(params) as any
      users.value = res.records
      total.value = res.total
    } finally {
      loading.value = false
    }
  }

  async function save(data: UserSaveRequest, id?: number) {
    if (id) {
      await userApi.update(id, data)
    } else {
      await userApi.create(data)
    }
  }

  async function remove(id: number) {
    await userApi.delete(id)
  }

  return { users, total, loading, fetchUsers, save, remove }
})
```

- [ ] **Step 4: 提交**

```bash
git add frontend/src/stores/tenant.ts frontend/src/stores/role.ts frontend/src/stores/user.ts
git commit -m "feat: add frontend Pinia stores for tenant/role/user management"
```

---

### Task 15: 公司管理页面（TenantView.vue）

**Files:**
- Create: `frontend/src/views/system/TenantView.vue`

- [ ] **Step 1: 创建公司管理页面**

```vue
<!-- TenantView.vue - 公司管理页面（仅平台管理员可见） -->
<template>
  <div class="page-content">
    <div class="card">
      <div class="card-header">
        <div class="filters">
          <el-input v-model="keyword" placeholder="搜索公司名" clearable style="width: 200px" @keyup.enter="search" />
          <el-button type="primary" @click="search">查询</el-button>
        </div>
        <div class="actions">
          <el-button type="primary" @click="openDialog()">添加公司</el-button>
        </div>
      </div>
    </div>

    <div class="card card--table">
      <el-table :data="store.tenants" v-loading="store.loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="公司名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="contactName" label="联系人" min-width="100" />
        <el-table-column prop="contactPhone" label="联系电话" min-width="120" />
        <el-table-column prop="expiredAt" label="到期时间" min-width="160" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :total="store.total"
        layout="total, sizes, prev, pager, next"
        :page-sizes="[10, 20, 50]"
        @change="fetchData"
      />
    </div>

    <!-- 弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑公司' : '添加公司'" width="550px" @close="resetForm">
      <el-form :model="form" label-width="120px">
        <el-form-item label="公司名称" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="form.contactName" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.contactPhone" />
        </el-form-item>
        <el-form-item label="到期时间">
          <el-date-picker v-model="form.expiredAt" type="datetime" placeholder="选择到期时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.statusBool" active-text="启用" inactive-text="禁用" />
        </el-form-item>

        <!-- 新建时显示管理员账号表单 -->
        <template v-if="!form.id">
          <el-divider content-position="left">管理员账号</el-divider>
          <el-form-item label="管理员用户名" required>
            <el-input v-model="form.adminUsername" />
          </el-form-item>
          <el-form-item label="管理员密码" required>
            <el-input v-model="form.adminPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="管理员姓名" required>
            <el-input v-model="form.adminRealName" />
          </el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useTenantStore } from '@/stores/tenant'
import type { Tenant } from '@/types/tenant'

const store = useTenantStore()
const keyword = ref('')
const page = ref(1)
const size = ref(20)
const dialogVisible = ref(false)

const defaultForm = {
  name: '', contactName: '', contactPhone: '', expiredAt: null as string | null,
  statusBool: true, adminUsername: '', adminPassword: '', adminRealName: ''
}
const form = reactive<Record<string, any>>({ ...defaultForm })

function resetForm() { Object.assign(form, { ...defaultForm }) }

function fetchData() {
  store.fetchTenants({ page: page.value, size: size.value, keyword: keyword.value })
}

function search() { page.value = 1; fetchData() }

function openDialog(tenant?: Tenant) {
  if (tenant) {
    Object.assign(form, {
      id: tenant.id, name: tenant.name, contactName: tenant.contactName,
      contactPhone: tenant.contactPhone, expiredAt: tenant.expiredAt,
      statusBool: tenant.status === 1
    })
  } else {
    resetForm()
  }
  dialogVisible.value = true
}

async function handleSave() {
  if (!form.name) return ElMessage.warning('公司名称不能为空')
  if (!form.id) {
    if (!form.adminUsername) return ElMessage.warning('管理员用户名不能为空')
    if (!form.adminPassword) return ElMessage.warning('管理员密码不能为空')
    if (!form.adminRealName) return ElMessage.warning('管理员姓名不能为空')
  }
  try {
    const payload: any = {
      name: form.name, contactName: form.contactName,
      contactPhone: form.contactPhone, expiredAt: form.expiredAt,
      status: form.statusBool ? 1 : 0
    }
    if (!form.id) {
      payload.adminUsername = form.adminUsername
      payload.adminPassword = form.adminPassword
      payload.adminRealName = form.adminRealName
    }
    await store.save(payload, form.id)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchData()
  } catch {}
}

async function handleDelete(row: Tenant) {
  await ElMessageBox.confirm('确定删除该公司？将同时删除其所有用户和角色', '确认', { type: 'warning' })
  try {
    await store.remove(row.id!)
    ElMessage.success('已删除')
    fetchData()
  } catch { ElMessage.error('删除失败') }
}

onMounted(() => fetchData())
</script>
```

- [ ] **Step 2: 提交**

```bash
git add frontend/src/views/system/TenantView.vue
git commit -m "feat: add tenant management page"
```

---

### Task 16: 用户管理页面（UserView.vue）

**Files:**
- Create: `frontend/src/views/system/UserView.vue`

- [ ] **Step 1: 创建用户管理页面**

创建 `frontend/src/views/system/UserView.vue`。采用与 DictView、ProductView、TenantView 相同的卡片+表格+弹窗模式：

**模板结构**：
```html
<div class="page-content">
  <div class="card">
    <div class="card-header">
      <div class="filters">
        <el-input v-model="keyword" placeholder="搜索用户名/姓名" clearable style="width: 220px" @keyup.enter="search" />
        <el-select v-if="isPlatformAdmin" v-model="filterTenantId" placeholder="所属公司" clearable style="width: 180px" @change="search">
          <el-option v-for="t in tenantOptions" :key="t.id" :label="t.name" :value="t.id" />
        </el-select>
        <el-button type="primary" @click="search">查询</el-button>
      </div>
      <div class="actions">
        <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
          批量删除{{ selectedIds.length > 0 ? ` (${selectedIds.length})` : '' }}
        </el-button>
        <el-button type="primary" @click="openDialog()">添加用户</el-button>
      </div>
    </div>
  </div>

  <div class="card card--table">
    <el-table :data="store.users" v-loading="store.loading" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="50" />
      <el-table-column prop="username" label="用户名" min-width="120" show-overflow-tooltip />
      <el-table-column prop="realName" label="姓名" min-width="100" />
      <el-table-column v-if="isPlatformAdmin" prop="tenantId" label="所属公司" min-width="120">
        <template #default="{ row }">{{ getTenantName(row.tenantId) }}</template>
      </el-table-column>
      <el-table-column prop="role" label="角色" min-width="100" />
      <el-table-column prop="expiredAt" label="到期时间" min-width="160" />
      <el-table-column prop="status" label="状态" width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" align="center" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-model:current-page="page" v-model:page-size="size"
      :total="store.total" layout="total, sizes, prev, pager, next"
      :page-sizes="[10, 20, 50]" @change="fetchData"
    />
  </div>

  <!-- 弹窗：新建时带密码，编辑时不带 -->
  <el-dialog v-model="dialogVisible" :title="form.id ? '编辑用户' : '添加用户'" width="500px" @close="resetForm">
    <el-form :model="form" label-width="100px">
      <el-form-item label="用户名" required><el-input v-model="form.username" /></el-form-item>
      <el-form-item label="密码" :required="!form.id">
        <el-input v-model="form.password" type="password" show-password :placeholder="form.id ? '留空则不修改' : '请输入密码'" />
      </el-form-item>
      <el-form-item label="姓名" required><el-input v-model="form.realName" /></el-form-item>
      <el-form-item v-if="isPlatformAdmin" label="所属公司">
        <el-select v-model="form.tenantId" clearable style="width:100%">
          <el-option v-for="t in tenantOptions" :key="t.id" :label="t.name" :value="t.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="角色" required>
        <el-select v-model="form.roleId" style="width:100%">
          <el-option v-for="r in roleOptions" :key="r.id" :label="r.name" :value="r.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="到期时间">
        <el-date-picker v-model="form.expiredAt" type="datetime" placeholder="选择到期时间" style="width:100%" />
      </el-form-item>
      <el-form-item label="状态">
        <el-switch v-model="form.statusBool" active-text="启用" inactive-text="禁用" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" @click="handleSave">保存</el-button>
    </template>
  </el-dialog>
</div>
```

**Script setup 关键逻辑**：
```typescript
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { tenantApi } from '@/api/tenant'
import { roleApi } from '@/api/role'
import type { User } from '@/types/user'
import type { Tenant } from '@/types/tenant'
import type { Role } from '@/types/role'

const store = useUserStore()
const keyword = ref('')
const filterTenantId = ref<number | undefined>()
const page = ref(1); const size = ref(20)
const selectedIds = ref<number[]>([])
const dialogVisible = ref(false)
const tenantOptions = ref<Tenant[]>([])
const roleOptions = ref<Role[]>([])

// 判断是否为平台管理员
const isPlatformAdmin = computed(() => {
  try {
    const u = JSON.parse(localStorage.getItem('user') || '{}')
    return u.role === 'admin'
  } catch { return false }
})

const defaultForm = {
  username: '', password: '', realName: '', tenantId: null as number | null,
  role: 'tenant_admin', roleId: null as number | null, expiredAt: null as string | null, statusBool: true
}
const form = ref<Record<string, any>>({ ...defaultForm })
function resetForm() { form.value = { ...defaultForm } }

function fetchData() {
  store.fetchUsers({ page: page.value, size: size.value, keyword: keyword.value, tenantId: filterTenantId.value })
}
function search() { page.value = 1; fetchData() }

function handleSelectionChange(selection: User[]) { selectedIds.value = selection.map(r => r.id!) }

function openDialog(user?: User) {
  if (user) {
    form.value = {
      id: user.id, username: user.username, password: '',
      realName: user.realName || '', tenantId: user.tenantId,
      role: user.role, roleId: user.roleId,
      expiredAt: user.expiredAt, statusBool: user.status === 1
    }
  } else { resetForm() }
  dialogVisible.value = true
}

async function handleSave() {
  if (!form.value.username.trim()) return ElMessage.warning('用户名不能为空')
  if (!form.value.id && !form.value.password) return ElMessage.warning('密码不能为空')
  if (!form.value.realName.trim()) return ElMessage.warning('姓名不能为空')
  if (!form.value.roleId) return ElMessage.warning('请选择角色')
  try {
    const payload: any = {
      username: form.value.username, realName: form.value.realName,
      role: form.value.role, roleId: form.value.roleId,
      expiredAt: form.value.expiredAt, status: form.value.statusBool ? 1 : 0
    }
    if (form.value.password) payload.password = form.value.password
    if (isPlatformAdmin.value) payload.tenantId = form.value.tenantId
    await store.save(payload, form.value.id)
    ElMessage.success('保存成功')
    dialogVisible.value = false; fetchData()
  } catch {}
}

async function handleDelete(row: User) {
  await ElMessageBox.confirm('确定删除该用户？', '确认', { type: 'warning' })
  try { await store.remove(row.id!); ElMessage.success('已删除'); fetchData() }
  catch { ElMessage.error('删除失败') }
}

async function handleBatchDelete() {
  await ElMessageBox.confirm(`确定删除选中的 ${selectedIds.value.length} 个用户？`, '批量删除', { type: 'warning' })
  try {
    for (const id of selectedIds.value) { await store.remove(id) }
    ElMessage.success(`已删除 ${selectedIds.value.length} 个用户`)
    selectedIds.value = []; fetchData()
  } catch { ElMessage.error('批量删除失败') }
}

function getTenantName(tenantId?: number | null) {
  if (tenantId == null) return '平台'
  return tenantOptions.value.find(t => t.id === tenantId)?.name || '-'
}

async function loadOptions() {
  try { tenantOptions.value = (await tenantApi.list({ page: 1, size: 100 }) as any).records }
  catch {}
  try { roleOptions.value = await roleApi.list() as any }
  catch {}
}

onMounted(async () => {
  await loadOptions()
  fetchData()
})
```

**关键区别**：
- 平台管理员可切换公司筛选 + 创建时手动选公司
- 公司管理员：过滤下拉不可见，创建用户时 tenantId 自动取当前值（后端 Service 处理）

- [ ] **Step 2: 提交**

```bash
git add frontend/src/views/system/UserView.vue
git commit -m "feat: add user management page"
```

---

### Task 17: 角色管理页面（RoleView.vue）

**Files:**
- Create: `frontend/src/views/system/RoleView.vue`

- [ ] **Step 1: 创建角色管理页面**

核心特色是权限配置面板——11个模块，每个模块三个单选按钮（无权限/只读/读写）。

```vue
<!-- RoleView.vue - 核心权限配置部分 -->
<el-form-item label="模块权限" required>
  <div v-for="m in modules" :key="m.key" class="perm-row">
    <span class="perm-label">{{ m.label }}</span>
    <el-radio-group v-model="permMap[m.key]">
      <el-radio value="">无权限</el-radio>
      <el-radio value="r">只读</el-radio>
      <el-radio value="rw">读写</el-radio>
    </el-radio-group>
  </div>
</el-form-item>
```

模块列表常量：
```typescript
const modules = [
  { key: 'dashboard', label: '工作台' },
  { key: 'inventory', label: '库存管理' },
  { key: 'leaders', label: '团长信息' },
  { key: 'orders', label: '订单处理' },
  { key: 'products', label: '商品管理' },
  { key: 'packing', label: '打包清单' },
  { key: 'shipping', label: '物流配送' },
  { key: 'finance', label: '财务中心' },
  { key: 'history', label: '历史查询' },
  { key: 'aftersales', label: '售后管理' },
  { key: 'dict', label: '码值管理' }
]
```

保存时将 permMap 转为 `["module:level", ...]` 格式提交。

- [ ] **Step 2: 提交**

```bash
git add frontend/src/views/system/RoleView.vue
git commit -m "feat: add role management page with module permission config"
```

---

### Task 18: 侧边栏 + 路由 + 登录页改造

**Files:**
- Modify: `frontend/src/router/index.ts`
- Modify: `frontend/src/components/layout/AppSidebar.vue`
- Modify: `frontend/src/views/LoginView.vue`

- [ ] **Step 1: 路由新增系统管理页面**

在 `router/index.ts` 中 `children` 数组新增：
```typescript
{
  path: '/tenants', name: 'Tenants',
  component: () => import('@/views/system/TenantView.vue')
},
{
  path: '/users', name: 'Users',
  component: () => import('@/views/system/UserView.vue')
},
{
  path: '/roles', name: 'Roles',
  component: () => import('@/views/system/RoleView.vue')
}
```

- [ ] **Step 2: 侧边栏新增系统管理分组**

在 `AppSidebar.vue` 的 `navItems` 数组中，在现有业务菜单下方新增一条分隔线（divider），然后追加 3 个菜单项。同时根据登录用户 role 判断"公司管理"是否可见（仅 admin 可见）。

新增菜单项：
```typescript
{ path: '/users', icon: 'UserFilled', label: '用户管理' },
{ path: '/roles', icon: 'Avatar', label: '角色管理' },
{ path: '/tenants', icon: 'OfficeBuilding', label: '公司管理', adminOnly: true }
```

侧边栏模板中使用 `v-if` 判断 `adminOnly`：
```html
<router-link
  v-for="item in navItems"
  :key="item.path"
  v-show="!item.adminOnly || isPlatformAdmin"
  ...
>
```

添加计算属性：
```typescript
const isPlatformAdmin = computed(() => {
  try {
    const u = JSON.parse(localStorage.getItem('user') || '{}')
    return u.role === 'admin'
  } catch { return false }
})
```

- [ ] **Step 3: 登录页接收到期提醒**

修改 `LoginView.vue` 的 `handleLogin` 方法，登录成功后检查返回的 `expiryWarning`：

```typescript
const res: any = await authApi.login(form.username, form.password)
localStorage.setItem('token', res.token)
localStorage.setItem('user', JSON.stringify({
  realName: res.user.realName,
  role: res.user.role,
  tenantId: res.user.tenantId,
  roleId: res.user.roleId
}))
if (res.expiryWarning) {
  ElMessage.warning(res.expiryWarning)
}
ElMessage.success('登录成功')
router.push('/dashboard')
```

- [ ] **Step 4: 提交**

```bash
git add frontend/src/router/index.ts frontend/src/components/layout/AppSidebar.vue frontend/src/views/LoginView.vue
git commit -m "feat: add system management routes, sidebar grouping, login expiry warning"
```

---

### Task 19: 前后端集成测试

- [ ] **Step 1: 重启后端**

```bash
kill $(lsof -ti:8080) 2>/dev/null
sleep 2
cd /Users/chenwei/claude/huiwei-system/backend && JAVA_HOME=/Users/chenwei/.local/jdk-21/Contents/Home M2_HOME=/Users/chenwei/.local/maven nohup /Users/chenwei/.local/maven/bin/mvn spring-boot:run -q > /tmp/huiwei.log 2>&1 &
```

- [ ] **Step 2: 全流程测试**

```bash
# 1. admin 登录 - 可看到所有公司/用户
# 2. admin 创建新公司 "测试公司B" - 自动生成管理员 testb_admin
# 3. testb_admin 登录 - 只能看到自己公司的数据
# 4. testb_admin 创建角色 "仓管员" - 只有库存读写、商品只读
# 5. testb_admin 创建用户并分配仓管员角色
# 6. 仓管员用户登录 - 验证只能看到库存和商品菜单，商品页面只能查看不能编辑
# 7. 仓管员尝试通过 API 调用删除商品 - 应返回 403
# 8. admin 给测试公司设置明天到期 - 验证到期提醒
```

- [ ] **Step 3: 启动前端验证 UI**

```bash
cd /Users/chenwei/claude/huiwei-system/frontend && npm run dev
```

- [ ] **Step 4: 提交**

```bash
git commit -m "chore: full integration test pass"
```

---

### Task 20: 更新文档

- [ ] **Step 1: 更新 schema.sql**
- [ ] **Step 2: 更新 CLAUDE.md（新增启动说明、表结构说明）**
- [ ] **Step 3: 更新 Obsidian 设计文档（标记已完成）**
- [ ] **Step 4: 提交**

```bash
git add docs/ CLAUDE.md
git commit -m "docs: update schema.sql and CLAUDE.md for permission system"
```
