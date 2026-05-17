# 回为内部数据系统

**技术栈**: Spring Boot 3.3.5 + Java 21 + MyBatis-Plus 3.5.9 + MySQL 8.0 | Vue 3 + TS + Element Plus + Pinia

## 强制规范

- **所有新增/修改的代码必须添加详细中文注释**（类、方法、关键逻辑行），后端用 Javadoc，前端用 JSDoc
- **功能开发/修改后必须同步更新 Obsidian 文档**：设计文档（API清单、版本）、实施计划（执行记录、完成状态）、README（进度行）、会话笔记。特别是和原计划有差异的地方。

## 关键踩坑

- MyBatis-Plus 3.5.9 分页需单独依赖 `mybatis-plus-jsqlparser`
- Entity 的 `createdAt`/`updatedAt` 自动填充需 `MyMetaObjectHandler` bean
- 前端 axios 拦截器已处理 blob 响应（导出），`responseType: 'blob'` 时跳过 JSON 解包
- Vue Router 5.x 路由守卫用 `return` 而非 `next()`
- **数据库表结构或初始化数据变更必须同步更新 `docs/database/schema.sql`**（建表语句、字段、约束、索引、注释、种子数据），确保该文件是完整的可部署建库脚本，始终与 `mysql -u root -phuiwei123 -h localhost huiwei` 中的实际结构一致

## 启动

```bash
# 后端 (8080)
cd backend && mvn spring-boot:run

# 前端 (3000)，/api 代理到 localhost:8080
cd frontend && npm run dev
```

## 数据库

MySQL: localhost:3306/huiwei | root / huiwei123

### 预设账号

| 用户名 | 密码 | 角色 | 说明 |
|--------|------|------|------|
| admin | admin123 | 平台管理员 | 跨所有公司，管理租户 |
| tenant_admin | admin123 | 公司管理员 | 默认公司管理员 |

### 权限系统

- **多租户**: 所有业务表含 `tenant_id`，MyBatis-Plus 插件自动注入 WHERE 条件
- **RBAC**: 租户 → 角色 → 用户，11 个模块，每个模块可设 r(只读)/rw(读写)
- **到期管理**: 定时任务每天凌晨2点扫描，到期自动禁用；登录时提前7天提醒
- **菜单系统**: 菜单存储在 `menus` 表，支持 3 级级联，可见性由角色权限决定，`/api/v1/menus/user` 返回当前用户可见菜单树
- **前端布局**: AppLayout → AppSidebar（可折叠） + AppHeader（折叠按钮 + 面包屑 + 用户） + AppTabBar（多标签页，支持固定/右键关闭/持久化） + keep-alive(router-view)
- **全局 Store**: useAppStore（侧边栏折叠状态）、useMenuStore（菜单树共享）、useTabStore（标签页状态 + localStorage 持久化）
- **菜单层级**: 公司管理/用户管理/角色管理/码值管理归属「系统管理」一级菜单下，路由前缀 `/system/*`
