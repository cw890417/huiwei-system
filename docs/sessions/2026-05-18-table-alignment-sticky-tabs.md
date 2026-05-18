---
title: 2026-05-18 表头排序对齐修复、sticky表头、全列排序、标签标题优化
date: 2026-05-18
project: huiwei-system
tags: [session, frontend, css, table, tabs]
---

## 完成事项

### 1. 表头排序箭头与数据列对齐修复（CSS）

**根因**：Element Plus 的 `showOverflowTooltip` 给数据列 `.cell` 加 inline `width: (列宽-1)px`，与 th/td 水平 padding 冲突导致 `.cell` 宽度不一致。同时排序箭头在内联流中占 24px 使表头文字偏左。

**修复**：
- `main.css`：th/td padding 去掉水平方向（`12px 16px` → `12px 0`），水平间距回归 `.cell { padding: 0 12px }`
- `main.css`：`.caret-wrapper { margin-right: -24px }` 负 margin 抵消箭头宽度，文字独立居中，窄列不溢出
- `main.css`：`.cell.el-tooltip { min-width: 0 }` 去除 Element Plus 默认的 50px 最小值

### 2. Sticky 表头启用

- `DataTable.vue`：取消注释 sticky 表头 CSS，滚动时表头吸附顶部

### 3. 全列添加排序

- 所有视图（LeaderView、ProductView、DictView、TenantView、UserView）的非 selection/操作列均添加 `sortable` 属性
- RoleView 已有，无需修改

### 4. 标签页标题仅显示当前菜单名

- `AppTabBar.vue`：`getTabInfo()` 标题从 `crumbs.map(c => c.name).join(' / ')` 改为 `crumbs[crumbs.length - 1].name`
- 二级菜单标签不再显示 "系统管理 / 用户管理"，只显示 "用户管理"
