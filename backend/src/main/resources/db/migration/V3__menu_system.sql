-- V3: 菜单权限系统 - 数据库驱动菜单

-- 1. 创建菜单定义表
CREATE TABLE IF NOT EXISTS menus (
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

-- 2. 插入预置菜单数据（沿用现有的14个菜单项）
INSERT INTO menus (id, name, path, icon, module, sort_order) VALUES
(1,  '工作台',   '/dashboard',  'DataAnalysis', 'dashboard',  1),
(2,  '库存管理', '/inventory',  'Box',          'inventory',  2),
(3,  '团长信息', '/leaders',    'User',         'leaders',    3),
(4,  '订单处理', '/orders',     'ShoppingCart', 'orders',     4),
(5,  '商品管理', '/products',   'PriceTag',     'products',   5),
(6,  '打包清单', '/packing',    'Document',     'packing',    6),
(7,  '物流配送', '/shipping',   'Van',          'shipping',   7),
(8,  '财务中心', '/finance',    'Money',        'finance',    8),
(9,  '历史查询', '/history',    'Clock',        'history',    9),
(10, '售后管理', '/aftersales', 'Warning',      'aftersales', 10),
(11, '码值管理', '/dict',       'Setting',      'dict',       11),
(12, '用户管理', '/users',      'UserFilled',   NULL,         12),
(13, '角色管理', '/roles',      'Avatar',       NULL,         13),
(14, '公司管理', '/tenants',    'OfficeBuilding', NULL,       14);
