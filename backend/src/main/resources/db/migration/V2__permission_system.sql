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
