-- V4: 菜单重组 - 新增「系统管理」一级菜单，归入公司/用户/角色/码值管理

-- 新增「系统管理」一级菜单（path=NULL 纯分组节点）
INSERT INTO menus (id, name, path, icon, module, sort_order) VALUES
(15, '系统管理', NULL, 'Setting', NULL, 11);

-- 将公司管理、用户管理、角色管理、码值管理归入系统管理下
-- 同时更新 sort_order
UPDATE menus SET parent_id = 15, sort_order = 1 WHERE id = 14;  -- 公司管理
UPDATE menus SET parent_id = 15, sort_order = 2 WHERE id = 12;  -- 用户管理
UPDATE menus SET parent_id = 15, sort_order = 3 WHERE id = 13;  -- 角色管理
UPDATE menus SET parent_id = 15, sort_order = 4 WHERE id = 11;  -- 码值管理
