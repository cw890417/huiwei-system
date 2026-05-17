-- 回为内部数据系统 数据库建表脚本
-- MySQL 8.0+

CREATE DATABASE IF NOT EXISTS huiwei DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE huiwei;

-- ============================================================
-- 基础设施
-- ============================================================

-- 租户表
CREATE TABLE tenants (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '公司名称',
    contact_name VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    expired_at DATETIME COMMENT '到期时间，NULL=永不过期',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公司/租户表';

-- 角色表
CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL COMMENT '所属公司ID',
    name VARCHAR(50) NOT NULL COMMENT '角色名称',
    description VARCHAR(200) COMMENT '角色描述',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_tenant (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 角色权限明细表
CREATE TABLE role_permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_id BIGINT NOT NULL COMMENT '角色ID',
    module VARCHAR(50) NOT NULL COMMENT '模块标识',
    perm_level VARCHAR(10) NOT NULL COMMENT 'r=只读 rw=读写',
    INDEX idx_role (role_id),
    UNIQUE INDEX uk_role_module (role_id, module)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限明细表';

-- 用户表
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    real_name VARCHAR(50),
    role VARCHAR(20) NOT NULL DEFAULT 'viewer' COMMENT 'admin/tenant_admin/editor/viewer',
    tenant_id BIGINT COMMENT '所属公司ID，平台管理员为NULL',
    role_id BIGINT COMMENT '角色ID',
    expired_at DATETIME COMMENT '个人到期时间，NULL=永不过期',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_tenant (tenant_id)
) ENGINE=InnoDB;

-- 登录日志表
CREATE TABLE login_logs (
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

-- 菜单定义表
CREATE TABLE menus (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id BIGINT COMMENT '父菜单ID，NULL=顶级',
    name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    path VARCHAR(100) COMMENT '前端路由路径',
    icon VARCHAR(50) COMMENT 'Element Plus 图标名',
    module VARCHAR(50) COMMENT '绑定的权限模块标识，NULL=纯分组节点',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序号',
    visible TINYINT NOT NULL DEFAULT 1 COMMENT '1显示 0隐藏',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_parent (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单定义表';

-- 菜单预置数据
INSERT INTO menus (id, parent_id, name, path, icon, module, sort_order) VALUES
(1,  NULL, '工作台',   '/dashboard',       'DataAnalysis',  'dashboard',  1),
(2,  NULL, '库存管理', '/inventory',       'Box',           'inventory',  2),
(3,  NULL, '团长信息', '/leaders',         'User',          'leaders',    3),
(4,  NULL, '订单处理', '/orders',          'ShoppingCart',  'orders',     4),
(5,  NULL, '商品管理', '/products',        'PriceTag',      'products',   5),
(6,  NULL, '打包清单', '/packing',         'Document',      'packing',    6),
(7,  NULL, '物流配送', '/shipping',        'Van',           'shipping',   7),
(8,  NULL, '财务中心', '/finance',         'Money',         'finance',    8),
(9,  NULL, '历史查询', '/history',         'Clock',         'history',    9),
(10, NULL, '售后管理', '/aftersales',      'Warning',       'aftersales', 10),
(15, NULL, '系统管理',  NULL,              'Setting',       NULL,         11),
(14, 15,   '公司管理', '/system/tenants',  'OfficeBuilding', NULL,        1),
(12, 15,   '用户管理', '/system/users',    'UserFilled',    NULL,         2),
(13, 15,   '角色管理', '/system/roles',    'Avatar',        NULL,         3),
(11, 15,   '码值管理', '/system/dict',     'Setting',       'dict',       4);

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

-- ============================================================
-- 基础数据
-- ============================================================

-- 团长表
CREATE TABLE leaders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 1 COMMENT '所属公司ID',
    name VARCHAR(100) NOT NULL COMMENT '团长姓名/店名',
    wx_name VARCHAR(100) COMMENT '微信名',
    wx_id VARCHAR(100) COMMENT '微信号',
    phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    address VARCHAR(500) COMMENT '详细地址',
    province VARCHAR(50),
    city VARCHAR(50),
    district VARCHAR(50),
    delivery_type VARCHAR(20) NOT NULL COMMENT '配送方式: 城配/自提/送市场/暂放',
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
    tenant_id BIGINT NOT NULL DEFAULT 1 COMMENT '所属公司ID',
    name VARCHAR(50) NOT NULL,
    sort_order INT DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 商品表
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 1 COMMENT '所属公司ID',
    code VARCHAR(50) COMMENT '编号',
    UNIQUE INDEX uk_code (code),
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

-- ============================================================
-- 核心业务
-- ============================================================

-- 库存表
CREATE TABLE inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 1 COMMENT '所属公司ID',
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
    tenant_id BIGINT NOT NULL DEFAULT 1 COMMENT '所属公司ID',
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
    tenant_id BIGINT NOT NULL DEFAULT 1 COMMENT '所属公司ID',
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
    tenant_id BIGINT NOT NULL DEFAULT 1 COMMENT '所属公司ID',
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
    tenant_id BIGINT NOT NULL DEFAULT 1 COMMENT '所属公司ID',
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

-- ============================================================
-- 打包 + 配送 + 财务
-- ============================================================

-- 延期配送表
CREATE TABLE deferred_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 1 COMMENT '所属公司ID',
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
    tenant_id BIGINT NOT NULL DEFAULT 1 COMMENT '所属公司ID',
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
    tenant_id BIGINT NOT NULL DEFAULT 1 COMMENT '所属公司ID',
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
    tenant_id BIGINT NOT NULL DEFAULT 1 COMMENT '所属公司ID',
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
    tenant_id BIGINT NOT NULL DEFAULT 1 COMMENT '所属公司ID',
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
    tenant_id BIGINT NOT NULL DEFAULT 1 COMMENT '所属公司ID',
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
    tenant_id BIGINT NOT NULL DEFAULT 1 COMMENT '所属公司ID',
    batch_date DATE NOT NULL,
    leader_id BIGINT NOT NULL,
    delivery_type VARCHAR(20),
    fee DECIMAL(10, 2) DEFAULT 0,
    is_paid TINYINT DEFAULT 0,
    paid_at DATETIME,
    INDEX idx_batch_date (batch_date)
) ENGINE=InnoDB;

-- ============================================================
-- 售后 + 归档
-- ============================================================

-- 售后记录表
CREATE TABLE after_sales_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 1 COMMENT '所属公司ID',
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
    tenant_id BIGINT NOT NULL DEFAULT 1 COMMENT '所属公司ID',
    batch_date DATE NOT NULL,
    module VARCHAR(50) COMMENT 'orders/packing/shipping',
    record_count INT DEFAULT 0,
    archived_by BIGINT,
    archived_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_batch_date (batch_date)
) ENGINE=InnoDB;

-- ===== 系统字典表（码值配置） =====
CREATE TABLE sys_dict (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    dict_type VARCHAR(50) NOT NULL COMMENT '字典类型（如 delivery_type）',
    dict_label VARCHAR(100) NOT NULL COMMENT '字典标签（显示名称）',
    dict_value VARCHAR(100) NOT NULL COMMENT '字典值（存储值）',
    sort_order INT DEFAULT 0 COMMENT '排序序号',
    status TINYINT DEFAULT 1 COMMENT '状态：1启用 0禁用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_dict_type (dict_type),
    UNIQUE INDEX uk_type_value (dict_type, dict_value)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统字典表';

-- 配送方式初始数据
INSERT INTO sys_dict (dict_type, dict_label, dict_value, sort_order) VALUES
('delivery_type', '城配', '城配', 1),
('delivery_type', '自提', '自提', 2),
('delivery_type', '送市场', '送市场', 3),
('delivery_type', '暂放', '暂放', 4);

-- 默认公司
INSERT INTO tenants (id, name, contact_name) VALUES (1, '默认团队', '系统');

-- 默认公司管理员角色（所有模块读写）
INSERT INTO roles (id, tenant_id, name, description) VALUES (1, 1, '管理员', '默认管理员角色，拥有所有模块权限');

-- 默认角色权限（全部11个模块读写）
INSERT INTO role_permissions (role_id, module, perm_level) VALUES
(1, 'dashboard', 'rw'), (1, 'inventory', 'rw'), (1, 'leaders', 'rw'),
(1, 'orders', 'rw'), (1, 'products', 'rw'), (1, 'packing', 'rw'),
(1, 'shipping', 'rw'), (1, 'finance', 'rw'), (1, 'history', 'rw'),
(1, 'aftersales', 'rw'), (1, 'dict', 'rw');

-- 平台管理员: admin / admin123
INSERT INTO users (username, password_hash, real_name, role, tenant_id, role_id, status)
VALUES ('admin', '$2a$10$O7YYjvhcYGXHXbpRpsmaXOnsIZ3chIz1iRlvLyErfWV0aGh4cJWB6', '系统管理员', 'admin', NULL, NULL, 1);

-- 公司管理员: tenant_admin / admin123
INSERT INTO users (username, password_hash, real_name, role, tenant_id, role_id, status)
VALUES ('tenant_admin', '$2a$10$O7YYjvhcYGXHXbpRpsmaXOnsIZ3chIz1iRlvLyErfWV0aGh4cJWB6', '公司管理员', 'tenant_admin', 1, 1, 1);
