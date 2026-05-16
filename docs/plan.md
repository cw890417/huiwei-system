# 回为内部数据系统 重构实施计划

> **For agentic workers:** 使用 superpowers:subagent-driven-development 或 superpowers:executing-plans 来逐任务实现。步骤使用 checkbox (`- [ ]`) 语法追踪。

**目标:** 用 Vue 3 + Spring Boot + MySQL 全量重构回为内部数据系统

**架构:** 前后端分离，Spring Modulith 模块化单体后端，Vue 3 + Pinia + Element Plus 前端，RESTful API 通信

**技术栈:** Java 17 + Spring Boot 3 + MyBatis-Plus + MySQL 8.0 | Vue 3 + TypeScript + Vite + Pinia + Element Plus

---

## 阶段0：基础设施

### Task 0.1: 创建 Spring Boot 后端脚手架

**文件:**
- 创建: `backend/pom.xml`
- 创建: `backend/src/main/java/com/huiwei/HuiweiApplication.java`
- 创建: `backend/src/main/resources/application.yml`

- [ ] **Step 1: 创建 pom.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.3.5</version>
    </parent>
    <groupId>com.huiwei</groupId>
    <artifactId>huiwei-system</artifactId>
    <version>1.0.0</version>
    <name>huiwei-system</name>
    <description>回为内部数据系统</description>
    <properties>
        <java.version>17</java.version>
        <spring-modulith.version>1.2.5</spring-modulith.version>
        <mybatis-plus.version>3.5.9</mybatis-plus.version>
        <jjwt.version>0.12.6</jjwt.version>
        <knife4j.version>4.5.0</knife4j.version>
    </properties>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.modulith</groupId>
            <artifactId>spring-modulith-starter-core</artifactId>
            <version>${spring-modulith.version}</version>
        </dependency>
        <dependency>
            <groupId>org.springframework.modulith</groupId>
            <artifactId>spring-modulith-events</artifactId>
            <version>${spring-modulith.version}</version>
        </dependency>
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
            <version>${mybatis-plus.version}</version>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>${jjwt.version}</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>com.github.xiaoymin</groupId>
            <artifactId>knife4j-openapi3-jakarta-spring-boot-starter</artifactId>
            <version>${knife4j.version}</version>
        </dependency>
        <dependency>
            <groupId>org.apache.poi</groupId>
            <artifactId>poi-ooxml</artifactId>
            <version>5.3.0</version>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] **Step 2: 创建 application.yml**

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/huiwei?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver
  modulith:
    events:
      jdbc-schema-initialization:
        enabled: true
  servlet:
    multipart:
      max-file-size: 50MB
      max-request-size: 100MB

mybatis-plus:
  mapper-locations: classpath*:/com/huiwei/**/*Mapper.xml
  global-config:
    db-config:
      id-type: auto
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl

jwt:
  secret: huiwei-system-jwt-secret-key-change-in-production-2026
  expiration: 86400000

knife4j:
  enable: true
  setting:
    language: zh-CN

huiwei:
  amap:
    key: 7ce568eb541076f4556d8e4aa3e6f46d
  warehouse:
    lng: 104.06
    lat: 30.67
    address: 四川省成都市彭州市蒙阳镇
```

- [ ] **Step 3: 创建 HuiweiApplication.java**

```java
package com.huiwei;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.modulith.Modulithic;

@SpringBootApplication
@Modulithic
public class HuiweiApplication {
    public static void main(String[] args) {
        SpringApplication.run(HuiweiApplication.class, args);
    }
}
```

- [ ] **Step 4: 验证**

```bash
cd /Users/chenwei/claude/huiwei-system/backend && mvn compile
```

---

### Task 0.2: 通用模块 - ApiResponse

**文件:**
- 创建: `backend/src/main/java/com/huiwei/common/dto/ApiResponse.java`
- 创建: `backend/src/main/java/com/huiwei/common/exception/BusinessException.java`
- 创建: `backend/src/main/java/com/huiwei/common/exception/GlobalExceptionHandler.java`

- [ ] **Step 1: 创建 ApiResponse.java**

```java
package com.huiwei.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private int code;
    private T data;
    private String message;

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(200, data, "success");
    }

    public static <T> ApiResponse<T> success() {
        return new ApiResponse<>(200, null, "success");
    }

    public static <T> ApiResponse<T> error(int code, String message) {
        return new ApiResponse<>(code, null, message);
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(400, null, message);
    }

    public static <T> ApiResponse<T> page(java.util.List<T> records, long total, int page, int size) {
        PageData<T> pageData = new PageData<>(records, total, page, size);
        return new ApiResponse<>(200, pageData, "success");
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PageData<T> {
        private java.util.List<T> records;
        private long total;
        private int page;
        private int size;
    }
}
```

- [ ] **Step 2: 创建 BusinessException.java**

```java
package com.huiwei.common.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
    private final int code;

    public BusinessException(String message) {
        super(message);
        this.code = 400;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
```

- [ ] **Step 3: 创建 GlobalExceptionHandler.java**

```java
package com.huiwei.common.exception;

import com.huiwei.common.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ApiResponse<Void> handleBusinessException(BusinessException e) {
        return ApiResponse.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleMaxUploadSize(MaxUploadSizeExceededException e) {
        return ApiResponse.error("文件大小超出限制（最大50MB）");
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<Void> handleException(Exception e) {
        return ApiResponse.error(500, "服务器内部错误: " + e.getMessage());
    }
}
```

---

### Task 0.3: JWT 认证

**文件:**
- 创建: `backend/src/main/java/com/huiwei/common/security/JwtTokenProvider.java`
- 创建: `backend/src/main/java/com/huiwei/common/security/JwtAuthenticationFilter.java`
- 创建: `backend/src/main/java/com/huiwei/common/security/UserDetailsServiceImpl.java`
- 创建: `backend/src/main/java/com/huiwei/common/entity/User.java`
- 创建: `backend/src/main/java/com/huiwei/common/mapper/UserMapper.java`
- 创建: `backend/src/main/java/com/huiwei/common/config/SecurityConfig.java`

- [ ] **Step 1: 创建 User.java**

```java
package com.huiwei.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("users")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String passwordHash;
    private String realName;
    private String role;       // admin, editor, viewer
    private String permissions; // JSON: {"orders":["read","write"],...}
    private Integer status;     // 1=启用, 0=禁用
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
```

- [ ] **Step 2: 创建 UserMapper.java**

```java
package com.huiwei.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huiwei.common.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
```

- [ ] **Step 3: 创建 JwtTokenProvider.java**

```java
package com.huiwei.common.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtTokenProvider {

    private final SecretKey key;
    private final long expiration;

    public JwtTokenProvider(@Value("${jwt.secret}") String secret,
                            @Value("${jwt.expiration}") long expiration) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    public String generateToken(Long userId, String username, String role) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);
        return Jwts.builder()
                .subject(username)
                .claim("userId", userId)
                .claim("role", role)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key)
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
```

- [ ] **Step 4: 创建 JwtAuthenticationFilter.java**

```java
package com.huiwei.common.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;

    public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = extractToken(request);
        if (token != null && jwtTokenProvider.validateToken(token)) {
            var claims = jwtTokenProvider.parseToken(token);
            var auth = new UsernamePasswordAuthenticationToken(
                    claims.getSubject(), null, java.util.List.of());
            SecurityContextHolder.getContext().setAuthentication(auth);
        }
        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String bearer = request.getHeader("Authorization");
        if (StringUtils.hasText(bearer) && bearer.startsWith("Bearer ")) {
            return bearer.substring(7);
        }
        return null;
    }
}
```

- [ ] **Step 5: 创建 SecurityConfig.java**

```java
package com.huiwei.common.config;

import com.huiwei.common.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/v1/auth/login").permitAll()
                .requestMatchers("/error").permitAll()
                .requestMatchers("/doc.html", "/webjars/**", "/v3/api-docs/**").permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
```

---

### Task 0.4: 数据库建表

**文件:**
- 创建: `docs/database/schema.sql`

- [ ] **完整 schema.sql**

```sql
CREATE DATABASE IF NOT EXISTS huiwei DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE huiwei;

-- 用户表
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    real_name VARCHAR(50),
    role VARCHAR(20) NOT NULL DEFAULT 'viewer' COMMENT 'admin/editor/viewer',
    permissions JSON COMMENT '{"orders":["read","write"],...}',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 操作日志表
CREATE TABLE operation_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    module VARCHAR(50) COMMENT '操作模块',
    action VARCHAR(50) COMMENT '操作类型',
    detail JSON COMMENT '操作详情',
    ip VARCHAR(50),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 团长表
CREATE TABLE leaders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '团长姓名/店名',
    wx_name VARCHAR(100) COMMENT '微信名',
    wx_id VARCHAR(100) COMMENT '微信号',
    phone VARCHAR(20) COMMENT '联系电话',
    address VARCHAR(500) COMMENT '详细地址',
    province VARCHAR(50),
    city VARCHAR(50),
    district VARCHAR(50),
    delivery_type VARCHAR(20) COMMENT '配送方式: 城配/自提/送市场/暂放',
    lng DECIMAL(10, 6) DEFAULT 0 COMMENT '经度',
    lat DECIMAL(10, 6) DEFAULT 0 COMMENT '纬度',
    delivery_fee DECIMAL(10, 2) DEFAULT 0 COMMENT '配送费',
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_name (name),
    INDEX idx_delivery_type (delivery_type)
) ENGINE=InnoDB;

-- 商品分类表
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    sort_order INT DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 商品表
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) COMMENT '编号',
    name VARCHAR(200) NOT NULL COMMENT '商品名称',
    spec VARCHAR(100) COMMENT '规格',
    category_id BIGINT,
    unit VARCHAR(20) COMMENT '单位: 箱/斤/个',
    convert_factor DECIMAL(10, 4) DEFAULT 1 COMMENT '换算系数',
    volume_factor DECIMAL(10, 4) DEFAULT 1 COMMENT '体积系数(标准箱=1)',
    cost_price DECIMAL(10, 2) DEFAULT 0 COMMENT '成本价',
    price DECIMAL(10, 2) DEFAULT 0 COMMENT '售价',
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_name (name),
    INDEX idx_category (category_id)
) ENGINE=InnoDB;

-- 库存表
CREATE TABLE inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL COMMENT '商品ID',
    location VARCHAR(100) COMMENT '库位',
    batch_no VARCHAR(100) COMMENT '生产批次',
    stock INT NOT NULL DEFAULT 0 COMMENT '实际库存',
    pending_deduct INT NOT NULL DEFAULT 0 COMMENT '待扣总数',
    produce_date DATE COMMENT '生产日期',
    expire_date DATE COMMENT '保质期',
    days_left INT DEFAULT 0 COMMENT '剩余天数',
    note VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_product (product_id),
    INDEX idx_location (location)
) ENGINE=InnoDB;

-- 库存待扣明细（按批次隔离）
CREATE TABLE inventory_deduct_detail (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    inventory_id BIGINT NOT NULL,
    batch_date DATE NOT NULL COMMENT '配送日期=批次号',
    deduct_qty INT NOT NULL COMMENT '该批次待扣数量',
    status VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT 'pending/deducted/cancelled',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_inventory (inventory_id),
    INDEX idx_batch_date (batch_date)
) ENGINE=InnoDB;

-- 订单导入批次表
CREATE TABLE order_batches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_date DATE NOT NULL COMMENT '配送日期=批次号',
    file_names JSON COMMENT '原始文件名列表',
    total_records INT DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'processing' COMMENT 'processing/confirmed/archived',
    created_by BIGINT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    confirmed_at DATETIME,
    INDEX idx_batch_date (batch_date)
) ENGINE=InnoDB;

-- 订单明细表
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_id BIGINT COMMENT '关联导入批次',
    order_type VARCHAR(20) COMMENT 'online/batch/add',
    buyer_name VARCHAR(100) COMMENT '买家',
    nick_name VARCHAR(100) COMMENT '昵称',
    leader_name VARCHAR(100) COMMENT '原始团长名',
    leader_id BIGINT COMMENT '匹配后的团长ID',
    product_name VARCHAR(200) COMMENT '原始商品名',
    product_id BIGINT COMMENT '匹配后的商品ID',
    spec VARCHAR(100),
    quantity INT DEFAULT 0,
    order_no VARCHAR(50) COMMENT '订单号',
    group_no VARCHAR(50) COMMENT '团号',
    match_status VARCHAR(20) DEFAULT 'unmatched' COMMENT 'matched/unmatched/split',
    delivery_type VARCHAR(20),
    row_data JSON COMMENT '原始Excel行数据',
    created_by BIGINT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_batch (batch_id),
    INDEX idx_leader (leader_id),
    INDEX idx_match_status (match_status)
) ENGINE=InnoDB;

-- 确认配送单
CREATE TABLE confirmed_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT COMMENT '原始订单ID',
    batch_date DATE NOT NULL,
    leader_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    spec VARCHAR(100),
    online_qty INT DEFAULT 0,
    batch_qty INT DEFAULT 0,
    add_qty INT DEFAULT 0,
    total_qty INT NOT NULL,
    delivery_type VARCHAR(20),
    cost_price DECIMAL(10, 2),
    is_deferred TINYINT DEFAULT 0 COMMENT '是否延期',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_batch_date (batch_date),
    INDEX idx_leader (leader_id)
) ENGINE=InnoDB;

-- 延期配送表
CREATE TABLE deferred_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    confirmed_order_id BIGINT NOT NULL,
    original_batch_date DATE NOT NULL,
    deferred_to_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'deferred' COMMENT 'deferred/merged/completed',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    merged_at DATETIME
) ENGINE=InnoDB;

-- 城配线路表
CREATE TABLE delivery_routes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_date DATE NOT NULL,
    route_name VARCHAR(100),
    driver_name VARCHAR(50),
    car_plate VARCHAR(20),
    car_type VARCHAR(30),
    route_order INT DEFAULT 0,
    status VARCHAR(20) DEFAULT 'draft',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_batch_date (batch_date)
) ENGINE=InnoDB;

-- 线路点位表
CREATE TABLE delivery_route_points (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    route_id BIGINT NOT NULL,
    leader_id BIGINT NOT NULL,
    sort_order INT DEFAULT 0,
    is_merged_pickup TINYINT DEFAULT 0 COMMENT '是否合并配送点',
    merged_leader_ids JSON COMMENT '合并配送时包含的子团长IDs',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_route (route_id)
) ENGINE=InnoDB;

-- 配送调度历史（学习数据）
CREATE TABLE dispatch_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_date DATE NOT NULL,
    dispatch_type VARCHAR(20) COMMENT 'manual/smart/import',
    routes_data JSON COMMENT '完整线路数据',
    source VARCHAR(20) COMMENT 'manual/import/smart',
    driver_feedback JSON COMMENT '司机评分反馈',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_batch_date (batch_date)
) ENGINE=InnoDB;

-- 车辆配置表
CREATE TABLE vehicles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    plate VARCHAR(20) NOT NULL COMMENT '车牌号',
    type VARCHAR(30) COMMENT '车型',
    capacity_boxes INT DEFAULT 400 COMMENT '容量(标准箱当量)',
    driver_name VARCHAR(50),
    is_active TINYINT DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 财务记录表
CREATE TABLE finance_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_date DATE NOT NULL,
    leader_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    spec VARCHAR(100),
    online_qty INT DEFAULT 0,
    offline_qty INT DEFAULT 0,
    unit_price DECIMAL(10, 2) DEFAULT 0,
    total_amount DECIMAL(10, 2) DEFAULT 0,
    payment_status VARCHAR(20) DEFAULT 'pending' COMMENT 'pending/confirmed/paid',
    paid_at DATETIME,
    remark VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_batch_date (batch_date),
    INDEX idx_leader (leader_id)
) ENGINE=InnoDB;

-- 配送费记录表
CREATE TABLE delivery_fee_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_date DATE NOT NULL,
    leader_id BIGINT NOT NULL,
    delivery_type VARCHAR(20),
    fee DECIMAL(10, 2) DEFAULT 0,
    is_paid TINYINT DEFAULT 0,
    paid_at DATETIME,
    INDEX idx_batch_date (batch_date)
) ENGINE=InnoDB;

-- 售后记录表
CREATE TABLE after_sales_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_date DATE,
    leader_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    order_id BIGINT,
    type VARCHAR(20) NOT NULL COMMENT 'refund/resend/exchange',
    quantity INT NOT NULL,
    reason VARCHAR(500),
    inventory_adjustment INT COMMENT '库存调整量',
    status VARCHAR(20) DEFAULT 'pending',
    handler_id BIGINT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at DATETIME
) ENGINE=InnoDB;

-- 归档记录表
CREATE TABLE archive_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_date DATE NOT NULL,
    module VARCHAR(50) COMMENT 'orders/packing/shipping',
    record_count INT DEFAULT 0,
    archived_by BIGINT,
    archived_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_batch_date (batch_date)
) ENGINE=InnoDB;

-- 插入默认管理员
INSERT INTO users (username, password_hash, real_name, role, permissions)
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '系统管理员', 'admin', '{"*":["*"]}');
-- 默认密码: admin123 (BCrypt加密，需启动后重新设置)
```

- [ ] **验证**

```bash
# 连接MySQL执行
mysql -u root -p < docs/database/schema.sql
```

---

### Task 0.5: 创建 Vue 3 前端脚手架

**文件:**
- 创建: `frontend/` (通过 Vite 脚手架)

- [ ] **Step 1: 创建 Vue 项目**

```bash
cd /Users/chenwei/claude/huiwei-system
npm create vue@latest frontend -- --typescript --router --pinia
cd frontend
npm install
npm install element-plus @element-plus/icons-vue axios xlsx
npm install -D @types/node
```

- [ ] **Step 2: 配置 vite.config.ts**

```typescript
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
```

- [ ] **Step 3: 创建 src/main.ts**

```typescript
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import 'element-plus/theme-chalk/dark/css-vars.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

import App from './App.vue'
import router from './router'
import './style.css'

const app = createApp(App)
app.use(createPinia())
app.use(router)
app.use(ElementPlus, { locale: zhCn })
import zhCn from 'element-plus/es/locale/lang/zh-cn'

for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.mount('#app')
```

- [ ] **Step 4: 配置 Axios (src/api/index.ts)**

```typescript
import axios from 'axios'
import type { AxiosInstance, AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const api: AxiosInstance = axios.create({
  baseURL: '/api/v1',
  timeout: 30000,
  headers: { 'Content-Type': 'application/json' }
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

api.interceptors.response.use(
  (response: AxiosResponse) => {
    const { code, data, message } = response.data
    if (code === 200) {
      return data
    }
    ElMessage.error(message || '请求失败')
    return Promise.reject(new Error(message))
  },
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      router.push('/login')
    }
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default api
```

- [ ] **Step 5: 配置 router (src/router/index.ts)**

```typescript
import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginView.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/components/layout/AppLayout.vue'),
    meta: { requiresAuth: true },
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/DashboardView.vue') },
      { path: 'inventory', name: 'Inventory', component: () => import('@/views/InventoryView.vue') },
      { path: 'leaders', name: 'Leaders', component: () => import('@/views/LeaderView.vue') },
      { path: 'orders', name: 'Orders', component: () => import('@/views/OrderView.vue') },
      { path: 'products', name: 'Products', component: () => import('@/views/ProductView.vue') },
      { path: 'packing', name: 'Packing', component: () => import('@/views/PackingView.vue') },
      { path: 'shipping', name: 'Shipping', component: () => import('@/views/ShippingView.vue') },
      { path: 'finance', name: 'Finance', component: () => import('@/views/FinanceView.vue') },
      { path: 'history', name: 'History', component: () => import('@/views/HistoryView.vue') },
      { path: 'aftersales', name: 'AfterSales', component: () => import('@/views/AfterSalesView.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth !== false && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
```

---

## 阶段1：团长管理 + 商品管理

### Task 1.1: 团长模块后端

**文件:**
- 创建: `backend/src/main/java/com/huiwei/leader/Leader.java`
- 创建: `backend/src/main/java/com/huiwei/leader/LeaderMapper.java`
- 创建: `backend/src/main/java/com/huiwei/leader/LeaderService.java`
- 创建: `backend/src/main/java/com/huiwei/leader/LeaderController.java`
- 创建: `backend/src/main/java/com/huiwei/leader/package-info.java`

- [ ] **Step 1: Leader.java**

```java
package com.huiwei.leader;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("leaders")
public class Leader {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String wxName;
    private String wxId;
    private String phone;
    private String address;
    private String province;
    private String city;
    private String district;
    private String deliveryType;
    private BigDecimal lng;
    private BigDecimal lat;
    private BigDecimal deliveryFee;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
```

- [ ] **Step 2: LeaderMapper.java**

```java
package com.huiwei.leader;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LeaderMapper extends BaseMapper<Leader> {
}
```

- [ ] **Step 3: LeaderService.java**

```java
package com.huiwei.leader;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.huiwei.common.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class LeaderService {

    private final LeaderMapper leaderMapper;

    public LeaderService(LeaderMapper leaderMapper) {
        this.leaderMapper = leaderMapper;
    }

    public IPage<Leader> page(int page, int size, String keyword, String deliveryType) {
        LambdaQueryWrapper<Leader> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Leader::getName, keyword);
        }
        if (deliveryType != null && !deliveryType.isEmpty()) {
            wrapper.eq(Leader::getDeliveryType, deliveryType);
        }
        wrapper.orderByDesc(Leader::getUpdatedAt);
        return leaderMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public Leader getById(Long id) {
        Leader leader = leaderMapper.selectById(id);
        if (leader == null) throw new BusinessException("团长不存在");
        return leader;
    }

    public Leader create(Leader leader) {
        leaderMapper.insert(leader);
        return leader;
    }

    public Leader update(Long id, Leader leader) {
        getById(id);
        leader.setId(id);
        leaderMapper.updateById(leader);
        return leader;
    }

    public void delete(Long id) {
        getById(id);
        leaderMapper.deleteById(id);
    }

    @Transactional
    public int importFromExcel(MultipartFile file) {
        try (InputStream is = file.getInputStream(); Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            int count = 0;
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                String name = getCellString(row, 0);
                if (name.isEmpty()) continue;
                Leader leader = new Leader();
                leader.setName(name);
                leader.setWxName(getCellString(row, 1));
                leader.setWxId(getCellString(row, 2));
                leader.setDeliveryType(getCellString(row, 3));
                leader.setPhone(getCellString(row, 4));
                leader.setAddress(getCellString(row, 5));
                // 检查重复
                var existing = leaderMapper.selectList(new LambdaQueryWrapper<Leader>().eq(Leader::getName, name));
                if (!existing.isEmpty()) {
                    leader.setId(existing.get(0).getId());
                    leaderMapper.updateById(leader);
                } else {
                    leaderMapper.insert(leader);
                }
                count++;
            }
            return count;
        } catch (Exception e) {
            throw new BusinessException("Excel解析失败: " + e.getMessage());
        }
    }

    private String getCellString(Row row, int col) {
        Cell cell = row.getCell(col);
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            default -> "";
        };
    }
}
```

- [ ] **Step 4: LeaderController.java**

```java
package com.huiwei.leader;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.huiwei.common.dto.ApiResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/leaders")
public class LeaderController {

    private final LeaderService leaderService;

    public LeaderController(LeaderService leaderService) {
        this.leaderService = leaderService;
    }

    @GetMapping
    public ApiResponse<IPage<Leader>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String deliveryType) {
        return ApiResponse.success(leaderService.page(page, size, keyword, deliveryType));
    }

    @GetMapping("/{id}")
    public ApiResponse<Leader> get(@PathVariable Long id) {
        return ApiResponse.success(leaderService.getById(id));
    }

    @PostMapping
    public ApiResponse<Leader> create(@RequestBody Leader leader) {
        return ApiResponse.success(leaderService.create(leader));
    }

    @PutMapping("/{id}")
    public ApiResponse<Leader> update(@PathVariable Long id, @RequestBody Leader leader) {
        return ApiResponse.success(leaderService.update(id, leader));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        leaderService.delete(id);
        return ApiResponse.success();
    }

    @PostMapping("/import")
    public ApiResponse<Integer> importLeaders(@RequestParam("file") MultipartFile file) {
        return ApiResponse.success(leaderService.importFromExcel(file));
    }
}
```

- [ ] **Step 5: package-info.java**

```java
@org.springframework.modulith.ApplicationModule(displayName = "团长管理")
package com.huiwei.leader;
```

### Task 1.2: 团长管理前端

**文件:**
- 创建: `frontend/src/types/leader.ts`
- 创建: `frontend/src/api/leader.ts`
- 创建: `frontend/src/stores/leader.ts`
- 创建: `frontend/src/views/LeaderView.vue`

- [ ] **Step 1: types/leader.ts**

```typescript
export interface Leader {
  id?: number
  name: string
  wxName: string
  wxId: string
  phone: string
  address: string
  province: string
  city: string
  district: string
  deliveryType: '城配' | '自提' | '送市场' | '暂放' | ''
  lng: number
  lat: number
  deliveryFee: number
}

export interface LeaderQuery {
  page: number
  size: number
  keyword?: string
  deliveryType?: string
}
```

- [ ] **Step 2: api/leader.ts**

```typescript
import api from './index'
import type { Leader } from '@/types/leader'

export const leaderApi = {
  list(params: { page: number; size: number; keyword?: string; deliveryType?: string }) {
    return api.get('/leaders', { params })
  },
  getById(id: number) {
    return api.get(`/leaders/${id}`)
  },
  create(data: Leader) {
    return api.post('/leaders', data)
  },
  update(id: number, data: Leader) {
    return api.put(`/leaders/${id}`, data)
  },
  delete(id: number) {
    return api.delete(`/leaders/${id}`)
  },
  importExcel(file: File) {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/leaders/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}
```

- [ ] **Step 3: stores/leader.ts**

```typescript
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { leaderApi } from '@/api/leader'
import type { Leader } from '@/types/leader'

export const useLeaderStore = defineStore('leader', () => {
  const leaders = ref<Leader[]>([])
  const total = ref(0)
  const loading = ref(false)

  async function fetchLeaders(params: { page: number; size: number; keyword?: string; deliveryType?: string }) {
    loading.value = true
    try {
      const res: any = await leaderApi.list(params)
      leaders.value = res.records
      total.value = res.total
    } finally {
      loading.value = false
    }
  }

  async function save(data: Leader) {
    if (data.id) {
      await leaderApi.update(data.id, data)
    } else {
      await leaderApi.create(data)
    }
  }

  async function remove(id: number) {
    await leaderApi.delete(id)
  }

  async function importLeaders(file: File) {
    return await leaderApi.importExcel(file)
  }

  return { leaders, total, loading, fetchLeaders, save, remove, importLeaders }
})
```

- [ ] **Step 4: views/LeaderView.vue**

```vue
<template>
  <div class="page-content">
    <div class="card">
      <div class="card-header">
        <h2>团长管理</h2>
        <div class="actions">
          <el-upload :before-upload="handleImport" :show-file-list="false" accept=".xlsx">
            <el-button type="default">📁 导入Excel</el-button>
          </el-upload>
          <el-button type="primary" @click="openDialog()">➕ 添加团长</el-button>
        </div>
      </div>
      <div class="filters">
        <el-input v-model="keyword" placeholder="搜索团长名" clearable style="width: 200px" @input="search" />
        <el-select v-model="deliveryType" placeholder="配送方式" clearable style="width: 140px" @change="search">
          <el-option label="城配" value="城配" />
          <el-option label="自提" value="自提" />
          <el-option label="送市场" value="送市场" />
          <el-option label="暂放" value="暂放" />
        </el-select>
      </div>
      <el-table :data="store.leaders" v-loading="store.loading" stripe>
        <el-table-column prop="name" label="团长姓名" min-width="120" />
        <el-table-column prop="wxName" label="微信名" width="120" />
        <el-table-column prop="phone" label="电话" width="130" />
        <el-table-column prop="deliveryType" label="配送方式" width="100">
          <template #default="{ row }">
            <el-tag :type="deliveryTagType(row.deliveryType)">{{ row.deliveryType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="address" label="地址" min-width="200" show-overflow-tooltip />
        <el-table-column prop="deliveryFee" label="配送费" width="100" />
        <el-table-column label="操作" width="140" fixed="right">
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
        @change="fetchData"
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑团长' : '添加团长'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="团长姓名" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="微信名">
          <el-input v-model="form.wxName" />
        </el-form-item>
        <el-form-item label="微信号">
          <el-input v-model="form.wxId" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="配送方式" required>
          <el-select v-model="form.deliveryType" style="width: 100%">
            <el-option label="城配" value="城配" />
            <el-option label="自提" value="自提" />
            <el-option label="送市场" value="送市场" />
            <el-option label="暂放" value="暂放" />
          </el-select>
        </el-form-item>
        <el-form-item label="配送费">
          <el-input-number v-model="form.deliveryFee" :min="0" :precision="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useLeaderStore } from '@/stores/leader'
import type { Leader } from '@/types/leader'

const store = useLeaderStore()
const keyword = ref('')
const deliveryType = ref('')
const page = ref(1)
const size = ref(20)
const dialogVisible = ref(false)

const defaultForm: Leader = { name: '', wxName: '', wxId: '', phone: '', address: '', province: '', city: '', district: '', deliveryType: '', lng: 0, lat: 0, deliveryFee: 0 }
const form = ref<Leader>({ ...defaultForm })

function deliveryTagType(type: string) {
  return type === '城配' ? 'success' : type === '自提' ? 'warning' : 'info'
}

function fetchData() {
  store.fetchLeaders({ page: page.value, size: size.value, keyword: keyword.value, deliveryType: deliveryType.value })
}

function search() { page.value = 1; fetchData() }

function openDialog(leader?: Leader) {
  form.value = leader ? { ...leader } : { ...defaultForm }
  dialogVisible.value = true
}

async function handleSave() {
  try {
    await store.save(form.value)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchData()
  } catch (e) { ElMessage.error('保存失败') }
}

async function handleDelete(row: Leader) {
  await ElMessageBox.confirm('确定删除该团长？', '确认', { type: 'warning' })
  try {
    await store.remove(row.id!)
    ElMessage.success('已删除')
    fetchData()
  } catch (e) { ElMessage.error('删除失败') }
}

async function handleImport(file: File) {
  try {
    const count = await store.importLeaders(file)
    ElMessage.success(`成功导入 ${count} 条记录`)
    fetchData()
  } catch (e) { ElMessage.error('导入失败') }
  return false // 阻止upload自动上传
}

fetchData()
</script>
```

---

### Task 1.3: 商品管理后端

按照刘长模块同样的 CRUD 模式，创建 `Product.java`, `Category.java`, `ProductMapper.java`, `ProductService.java`, `ProductController.java`，参照设计文档的 API 接口。

### Task 1.4: 商品管理前端

创建 `types/product.ts`, `api/product.ts`, `stores/product.ts`, `views/ProductView.vue`，参照团长管理的前端模式。

---

## 阶段2：库存管理 + 订单处理

### Task 2.1: 库存管理后端

创建 inventory 模块的 Entity、Mapper、Service、Controller。核心接口：
- `POST /inventory/import` — Excel导入
- `POST /inventory/deduct` — 按批次扣库存
- `POST /inventory/deduct-all` — 全局扣库存
- `GET /inventory/batches` — 查看批次待扣状态

### Task 2.2: 库存管理前端

创建 `views/InventoryView.vue`，含库存表格、搜索过滤、手动录入弹窗、批次扣库存功能。

### Task 2.3: 订单处理后端

创建 order 模块。核心业务：
- `POST /orders/upload` — 上传Excel文件，解析合并
- `POST /orders/parse` — 解析合并并自动匹配团长+商品
- `POST /orders/confirm` — 确认配送，发布 OrderConfirmedEvent
- `POST /orders/cancel-confirm` — 取消确认
- `POST /orders/batch-match` — 批量自动匹配

**OrderConfirmedEvent.java:**

```java
package com.huiwei.order;

public record OrderConfirmedEvent(String batchDate) {}
```

### Task 2.4: 订单处理前端

创建 `views/OrderView.vue`，含多文件上传拖拽区、订单匹配表格（红色未匹配/蓝色需拆分/绿色已匹配）、确认配送日期选择。

---

## 阶段3：打包清单 + 物流配送 + 财务中心

### Task 3.1: 打包清单后端

packing 模块监听 `OrderConfirmedEvent`，生成打包数据。核心接口：
- `GET /packing` — 按批次+团长分组返回打包清单
- `POST /packing/defer` — 延期配送
- `GET /packing/summary` — 配货汇总

**OrderConfirmedListener.java:**

```java
package com.huiwei.packing;

import com.huiwei.order.OrderConfirmedEvent;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
public class OrderConfirmedListener {
    private final PackingService packingService;
    public OrderConfirmedListener(PackingService packingService) { this.packingService = packingService; }

    @ApplicationModuleListener
    public void onOrderConfirmed(OrderConfirmedEvent event) {
        packingService.generatePacking(event.batchDate());
    }
}
```

### Task 3.2: 打包清单前端

创建 `views/PackingView.vue`，按团长分组卡片展示、单张/全部打印、延期按钮、配货汇总弹窗。

### Task 3.3: 物流配送后端

创建 shipping 模块。核心：
- 线路 CRUD（`DeliveryRoute`, `DeliveryRoutePoint`）
- 智能调度算法移植（`DispatchAlgorithm.java`）
- 合并配送组管理

**DispatchAlgorithm 核心结构:**

```java
package com.huiwei.shipping;

import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class DispatchAlgorithm {

    // K-Means聚类分组
    public List<List<DispatchPoint>> kMeansCluster(List<DispatchPoint> points, int k) { /* 移植自app_v2.js */ }

    // 经验修正（strongPairs/weakPairs）
    public void applyExperienceCorrection(List<List<DispatchPoint>> clusters, List<Cooccurrence> history) { /* ... */ }

    // 装载率均衡
    public void balanceLoadRates(List<List<DispatchPoint>> clusters, List<Vehicle> vehicles) { /* ... */ }

    // 2-opt路径优化
    public List<DispatchPoint> optimizeRoute(List<DispatchPoint> route, double warehouseLng, double warehouseLat) { /* ... */ }

    // 两点距离（Haversine公式）
    private double distance(double lng1, double lat1, double lng2, double lat2) {
        double R = 6371000;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat/2)*Math.sin(dLat/2) + Math.cos(Math.toRadians(lat1))*Math.cos(Math.toRadians(lat2))*Math.sin(dLng/2)*Math.sin(dLng/2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
    }
}
```

### Task 3.4: 物流配送前端

创建 `views/ShippingView.vue`，含线路面板（拖拽）、智能调度工作台、地图预览组件 (`MapPreview.vue`)、合并配送面板 (`MergeGroupPanel.vue`)、配送单打印。

### Task 3.5: 财务中心后端

finance 模块监听 `OrderConfirmedEvent` 初始化财务记录，核心接口：
- `GET /finance/summary` — 财务汇总
- `GET /finance/records` — 收款明细
- `POST /finance/records/batch-pay` — 批量标记已付款

### Task 3.6: 财务中心前端

创建 `views/FinanceView.vue`，含收支统计卡片、收款明细表格、配送费清单。

---

## 阶段4：售后管理 + 历史查询

### Task 4.1: 售后管理后端

创建 aftersales 模块，CRUD + 库存调整联动。

### Task 4.2: 售后管理前端

创建 `views/AfterSalesView.vue`。

### Task 4.3: 历史查询后端

创建 history 模块，按日期范围查询 + 归档 + 导出。

### Task 4.4: 历史查询前端

创建 `views/HistoryView.vue`。

---

## 阶段5：仪表盘 + 布局

### Task 5.1: 布局组件

**文件:**
- 创建: `frontend/src/components/layout/AppLayout.vue`
- 创建: `frontend/src/components/layout/AppSidebar.vue`
- 创建: `frontend/src/components/layout/AppHeader.vue`
- 创建: `frontend/src/components/layout/ProgressBar.vue`

**AppLayout.vue:**

```vue
<template>
  <div class="app">
    <AppSidebar />
    <div class="main">
      <AppHeader />
      <ProgressBar />
      <router-view />
    </div>
  </div>
</template>

<script setup lang="ts">
import AppSidebar from './AppSidebar.vue'
import AppHeader from './AppHeader.vue'
import ProgressBar from './ProgressBar.vue'
</script>

<style scoped>
.app { display: flex; min-height: 100vh; }
.main { flex: 1; padding: 24px; background: #0a0a0f; overflow-y: auto; }
</style>
```

### Task 5.2: 仪表盘

创建 `views/DashboardView.vue` + `dashboard/` 后端模块，聚合统计。

### Task 5.3: 登录页面

创建 `views/LoginView.vue` + 登录 API。

---

## 实施顺序总结

| 阶段 | 任务数 | 预计工时 | 依赖 |
|------|--------|----------|------|
| 0 | 5 (基础设施) | 2天 | 无 |
| 1 | 4 (团长+商品) | 2天 | 阶段0 |
| 2 | 4 (库存+订单) | 3天 | 阶段1 |
| 3 | 6 (打包+配送+财务) | 5天 | 阶段2 |
| 4 | 4 (售后+历史) | 2天 | 阶段3 |
| 5 | 3 (仪表盘+布局+登录) | 1天 | 阶段4 |
| **合计** | **26 tasks** | **~15天** | |
