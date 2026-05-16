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
- **数据库表结构变更必须同步更新 `docs/database/schema.sql`**（字段、约束、索引、注释），确保该文件始终与 `mysql -u root -phuiwei123 -h localhost huiwei` 中的实际表结构一致

## 启动

```bash
# 后端 (8080)
cd backend && mvn spring-boot:run

# 前端 (3000)，/api 代理到 localhost:8080
cd frontend && npm run dev
```

## 数据库

MySQL: localhost:3306/huiwei | root / huiwei123
管理员: admin / admin123
