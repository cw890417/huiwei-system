# 回为内部数据系统 重构架构设计

## 一、技术栈

| 层 | 技术 | 版本 |
|----|------|------|
| 前端框架 | Vue 3 + TypeScript | Vue 3.4+ |
| 构建工具 | Vite | 6.x |
| UI 组件库 | Element Plus | 2.x |
| 状态管理 | Pinia | 2.x |
| HTTP 客户端 | Axios | 1.x |
| Excel 处理 | SheetJS (xlsx) | 0.20+ |
| 后端框架 | Spring Boot 3 + Java 17 | 3.3+ |
| ORM | MyBatis-Plus | 3.5+ |
| 数据库 | MySQL | 8.0+ |
| 认证 | Spring Security + JWT (jjwt) | 0.12+ |
| API 文档 | Knife4j (Swagger) | 4.x |
| 架构模式 | Spring Modulith（模块化单体） | 1.x |
| 部署 | Nginx (前端) + java -jar (后端) | |

## 二、项目结构

```
huiwei-system/
├── frontend/                       # Vue 3 前端
│   ├── src/
│   │   ├── router/index.ts
│   │   ├── stores/
│   │   │   ├── auth.ts
│   │   │   ├── leader.ts
│   │   │   ├── product.ts
│   │   │   ├── inventory.ts
│   │   │   ├── order.ts
│   │   │   ├── packing.ts
│   │   │   ├── shipping.ts
│   │   │   └── finance.ts
│   │   ├── views/
│   │   │   ├── LoginView.vue
│   │   │   ├── DashboardView.vue
│   │   │   ├── InventoryView.vue
│   │   │   ├── LeaderView.vue
│   │   │   ├── OrderView.vue
│   │   │   ├── ProductView.vue
│   │   │   ├── PackingView.vue
│   │   │   ├── ShippingView.vue
│   │   │   ├── FinanceView.vue
│   │   │   ├── HistoryView.vue
│   │   │   └── AfterSalesView.vue
│   │   ├── components/
│   │   │   ├── layout/
│   │   │   │   ├── AppLayout.vue
│   │   │   │   ├── AppSidebar.vue
│   │   │   │   ├── AppHeader.vue
│   │   │   │   └── ProgressBar.vue
│   │   │   ├── common/
│   │   │   │   ├── DataTable.vue
│   │   │   │   ├── FileUpload.vue
│   │   │   │   ├── ExcelImport.vue
│   │   │   │   ├── SearchFilter.vue
│   │   │   │   └── ConfirmDialog.vue
│   │   │   ├── order/
│   │   │   │   ├── OrderFileList.vue
│   │   │   │   ├── OrderMatchTable.vue
│   │   │   │   └── OrderConfirmDialog.vue
│   │   │   ├── packing/
│   │   │   │   ├── PackingCard.vue
│   │   │   │   └── PackingSummary.vue
│   │   │   ├── shipping/
│   │   │   │   ├── RouteCard.vue
│   │   │   │   ├── LeaderDraggable.vue
│   │   │   │   ├── DispatchPanel.vue
│   │   │   │   ├── MapPreview.vue
│   │   │   │   └── MergeGroupPanel.vue
│   │   │   └── finance/
│   │   │       ├── FinanceSummary.vue
│   │   │       └── DeliveryFeeTable.vue
│   │   ├── api/
│   │   │   ├── index.ts
│   │   │   ├── auth.ts
│   │   │   ├── leader.ts
│   │   │   ├── product.ts
│   │   │   ├── inventory.ts
│   │   │   ├── order.ts
│   │   │   ├── packing.ts
│   │   │   ├── shipping.ts
│   │   │   ├── finance.ts
│   │   │   ├── history.ts
│   │   │   ├── aftersales.ts
│   │   │   └── dashboard.ts
│   │   ├── types/
│   │   │   ├── common.ts
│   │   │   ├── leader.ts
│   │   │   ├── product.ts
│   │   │   ├── inventory.ts
│   │   │   ├── order.ts
│   │   │   ├── packing.ts
│   │   │   ├── shipping.ts
│   │   │   ├── finance.ts
│   │   │   ├── history.ts
│   │   │   └── aftersales.ts
│   │   ├── utils/
│   │   │   ├── excel.ts
│   │   │   ├── date.ts
│   │   │   └── print.ts
│   │   ├── App.vue
│   │   ├── main.ts
│   │   └── style.css
│   ├── index.html
│   ├── vite.config.ts
│   ├── tsconfig.json
│   └── package.json
│
├── backend/                        # Spring Boot 后端
│   └── src/main/java/com/huiwei/
│       ├── HuiweiApplication.java
│       ├── common/
│       │   ├── config/
│       │   │   ├── SecurityConfig.java
│       │   │   ├── WebMvcConfig.java
│       │   │   └── MyBatisPlusConfig.java
│       │   ├── security/
│       │   │   ├── JwtTokenProvider.java
│       │   │   ├── JwtAuthenticationFilter.java
│       │   │   └── UserDetailsServiceImpl.java
│       │   ├── exception/
│       │   │   ├── GlobalExceptionHandler.java
│       │   │   └── BusinessException.java
│       │   ├── dto/
│       │   │   └── ApiResponse.java
│       │   └── util/
│       │       └── ExcelUtils.java
│       ├── leader/                 # 团长模块
│       │   ├── Leader.java
│       │   ├── LeaderController.java
│       │   ├── LeaderService.java
│       │   ├── LeaderMapper.java
│       │   └── package-info.java
│       ├── product/                # 商品模块
│       │   ├── Product.java
│       │   ├── Category.java
│       │   ├── ProductController.java
│       │   ├── ProductService.java
│       │   ├── ProductMapper.java
│       │   └── package-info.java
│       ├── inventory/              # 库存模块
│       │   ├── Inventory.java
│       │   ├── InventoryDeductDetail.java
│       │   ├── InventoryController.java
│       │   ├── InventoryService.java
│       │   ├── InventoryMapper.java
│       │   └── package-info.java
│       ├── order/                  # 订单模块
│       │   ├── Order.java
│       │   ├── OrderBatch.java
│       │   ├── ConfirmedOrder.java
│       │   ├── OrderController.java
│       │   ├── OrderService.java
│       │   ├── OrderMapper.java
│       │   ├── OrderConfirmedEvent.java
│       │   └── package-info.java
│       ├── packing/                # 打包模块
│       │   ├── PackingController.java
│       │   ├── PackingService.java
│       │   ├── OrderConfirmedListener.java
│       │   └── package-info.java
│       ├── shipping/               # 配送模块
│       │   ├── DeliveryRoute.java
│       │   ├── DeliveryRoutePoint.java
│       │   ├── DispatchHistory.java
│       │   ├── Vehicle.java
│       │   ├── ShippingController.java
│       │   ├── ShippingService.java
│       │   ├── DispatchAlgorithm.java
│       │   └── package-info.java
│       ├── finance/                # 财务模块
│       │   ├── FinanceRecord.java
│       │   ├── DeliveryFeeRecord.java
│       │   ├── FinanceController.java
│       │   ├── FinanceService.java
│       │   └── package-info.java
│       ├── history/                # 历史模块
│       │   ├── ArchiveRecord.java
│       │   ├── HistoryController.java
│       │   ├── HistoryService.java
│       │   └── package-info.java
│       ├── aftersales/             # 售后模块
│       │   ├── AfterSalesRecord.java
│       │   ├── AfterSalesController.java
│       │   ├── AfterSalesService.java
│       │   └── package-info.java
│       └── dashboard/              # 仪表盘
│           ├── DashboardController.java
│           ├── DashboardService.java
│           └── package-info.java
│
└── docs/                           # 文档
    ├── architecture.md             # 本文件
    ├── database/
    │   └── schema.sql              # 数据库建表脚本
    └── plan.md                     # 实施计划
```

## 三、后端模块依赖关系

基于 Spring Modulith，模块间通过事件通信，编译时验证边界：

```
common/           ← 所有模块依赖（工具类、异常、DTO）
leader/           ← 无业务依赖
product/          ← 无业务依赖
inventory/        ← 依赖 product
order/            ← 依赖 leader + product
packing/          ← 依赖 order + leader + product
shipping/         ← 依赖 order + leader + product
finance/          ← 依赖 order + product
history/          ← 依赖 order + packing + shipping
aftersales/       ← 依赖 order + inventory
dashboard/        ← 依赖所有模块（只读聚合查询）
```

### 关键跨模块事件

| 事件 | 发布者 | 订阅者 |
|------|--------|--------|
| `OrderConfirmedEvent` | order | inventory, packing, finance |
| `InventoryDeductedEvent` | inventory | dashboard |
| `ArchiveCompletedEvent` | history | dashboard |
| `DeferredOrderEvent` | packing | order, inventory |

## 四、数据库表设计

共 18 张表。完整 SQL 见 `docs/database/schema.sql`。

### 基础设施（2表）
- `users` — 用户表
- `operation_logs` — 操作日志

### 基础数据（3表）
- `leaders` — 团长信息（含地址坐标）
- `categories` — 商品分类
- `products` — 商品信息（含换算系数、体积系数、价格）

### 核心业务（5表）
- `inventory` — 库存表
- `inventory_deduct_detail` — 库存待扣明细（按批次）
- `order_batches` — 订单导入批次
- `orders` — 订单明细
- `confirmed_orders` — 确认配送单

### 打包+配送+财务（7表）
- `deferred_orders` — 延期配送
- `delivery_routes` — 城配线路
- `delivery_route_points` — 线路点位
- `dispatch_history` — 调度历史（学习数据）
- `vehicles` — 车辆配置
- `finance_records` — 财务记录
- `delivery_fee_records` — 配送费记录

### 售后+归档（2表）
- `after_sales_records` — 售后记录
- `archive_records` — 归档索引

## 五、API 接口规范

55 个 REST API 端点。

通用规范：
- Base URL: `/api/v1`
- 认证: `Header Authorization: Bearer <JWT>`
- 响应: `{ code, data, message }`
- 分页: `{ code, data: { records, total, page, size }, message }`
- 文件上传: `multipart/form-data`

### 阶段0：认证
```
POST   /api/v1/auth/login
POST   /api/v1/auth/logout
GET    /api/v1/auth/me
POST   /api/v1/auth/refresh
```

### 阶段1：团长 + 商品
```
GET    /api/v1/leaders
GET    /api/v1/leaders/{id}
POST   /api/v1/leaders
PUT    /api/v1/leaders/{id}
DELETE /api/v1/leaders/{id}
POST   /api/v1/leaders/import
GET    /api/v1/leaders/export
POST   /api/v1/leaders/batch-resolve

GET    /api/v1/categories
POST   /api/v1/categories
PUT    /api/v1/categories/{id}
DELETE /api/v1/categories/{id}

GET    /api/v1/products
GET    /api/v1/products/{id}
POST   /api/v1/products
PUT    /api/v1/products/{id}
POST   /api/v1/products/import
GET    /api/v1/products/export
```

### 阶段2：库存 + 订单
```
GET    /api/v1/inventory
POST   /api/v1/inventory
PUT    /api/v1/inventory/{id}
POST   /api/v1/inventory/import
GET    /api/v1/inventory/export
POST   /api/v1/inventory/deduct
POST   /api/v1/inventory/deduct-all
GET    /api/v1/inventory/batches
DELETE /api/v1/inventory/clear

POST   /api/v1/orders/upload
GET    /api/v1/orders/files
DELETE /api/v1/orders/files/{id}
POST   /api/v1/orders/parse
GET    /api/v1/orders/processed
PUT    /api/v1/orders/{id}
POST   /api/v1/orders/confirm
POST   /api/v1/orders/cancel-confirm
GET    /api/v1/orders/confirmed
POST   /api/v1/orders/batch-match
```

### 阶段3：打包 + 配送 + 财务
```
GET    /api/v1/packing
POST   /api/v1/packing/defer
POST   /api/v1/packing/undo-defer/{id}
GET    /api/v1/packing/summary

GET    /api/v1/shipping/leaders
GET    /api/v1/shipping/routes
POST   /api/v1/shipping/routes
PUT    /api/v1/shipping/routes/{id}
DELETE /api/v1/shipping/routes/{id}
POST   /api/v1/shipping/routes/reorder
POST   /api/v1/shipping/dispatch/smart
POST   /api/v1/shipping/dispatch/confirm
POST   /api/v1/shipping/routes/import
GET    /api/v1/shipping/routes/export
POST   /api/v1/shipping/merge-groups
GET    /api/v1/shipping/merge-groups

GET    /api/v1/vehicles
POST   /api/v1/vehicles
PUT    /api/v1/vehicles/{id}
DELETE /api/v1/vehicles/{id}

GET    /api/v1/shipping/config
PUT    /api/v1/shipping/config

GET    /api/v1/finance/summary
GET    /api/v1/finance/records
PUT    /api/v1/finance/records/{id}
POST   /api/v1/finance/records/batch-pay
GET    /api/v1/finance/delivery-fees
GET    /api/v1/finance/export
```

### 阶段4：售后 + 历史
```
GET    /api/v1/after-sales
POST   /api/v1/after-sales
PUT    /api/v1/after-sales/{id}
DELETE /api/v1/after-sales/{id}

GET    /api/v1/history/dates
GET    /api/v1/history/orders
GET    /api/v1/history/packing
GET    /api/v1/history/shipping
POST   /api/v1/history/archive
GET    /api/v1/history/archived-batches
POST   /api/v1/history/export
```

### 阶段5：仪表盘
```
GET    /api/v1/dashboard/stats
GET    /api/v1/dashboard/progress
GET    /api/v1/dashboard/batch-status
```

## 六、开发顺序

| 阶段 | 模块 | 后端 | 前端 | 验收 |
|------|------|------|------|------|
| 0 | 基础设施 | Spring Boot 脚手架、Security+JWT、MySQL建表 | Vite + Vue3 + Router + Pinia + Axios + Element Plus | 登录/登出正常 |
| 1 | 团长管理 | Entity+Mapper+Service+Controller+Excel导入导出 | LeaderView + Store + API | 团长CRUD、导入导出 |
| 1 | 商品管理 | 同上 + 分类管理 | ProductView + Store + API | 商品CRUD、分类、导入导出 |
| 2 | 库存管理 | 库存CRUD + 入库 + 扣库（全局+按批次） | InventoryView + Store + API | 导入库存、查看、扣库存 |
| 2 | 订单处理 | 文件上传 + 解析合并 + 自动匹配 + 确认配送 | OrderView + Store + API | 导入订单、匹配、确认 |
| 3 | 打包清单 | 打包数据查询 + 延期 + 配货汇总 | PackingView + Store + API + 打印 | 打包单、延期、打印 |
| 3 | 物流配送 | 线路CRUD + 智能调度算法移植(Java) + 合并配送 | ShippingView + Store + API + 拖拽组件 + 地图 | 手动排线、智能调度、打印 |
| 3 | 财务中心 | 财务汇总计算 + 配送费 + 收款标记 | FinanceView + Store + API | 汇总、收款、导出 |
| 4 | 售后管理 | 售后CRUD + 库存调整 | AfterSalesView + Store + API | 售后登记、处理 |
| 4 | 历史查询 | 按日期查询 + 归档 + 导出 | HistoryView + Store + API | 历史查询、归档 |
| 5 | 仪表盘 | 聚合统计查询 | DashboardView + Store + API | 统计数字、流程状态 |

## 七、跨模块事件流

### 订单确认事件流
```
POST /api/v1/orders/confirm { batchDate: "2026-05-15" }
  → OrderService: 验证所有订单已匹配 → 写入 confirmed_orders
  → 发布 OrderConfirmedEvent
  → InventoryService 监听: 写入 inventory_deduct_detail
  → PackingService 监听: 生成打包数据
  → FinanceService 监听: 初始化财务记录
  → 返回成功
```

### 库存扣减事件流
```
POST /api/v1/inventory/deduct { batchDate, ids[] }
  → InventoryService: 扣减 stock，清除 pending_deduct
  → 发布 InventoryDeductedEvent
  → DashboardService 监听: 刷新统计
```

### 归档事件流
```
POST /api/v1/history/archive { batchDates[] }
  → HistoryService: 检查扣库状态 → 写入 archive_records
  → 从 confirmed_orders 移除该批次数据
  → 发布 ArchiveCompletedEvent
  → DashboardService 监听: 刷新流程进度
```

## 八、关键设计决策

1. **智能调度算法从 JS 移植到 Java** — 源码在 app_v2.js 的 `smartDispatch()` 系列函数中，用 Java 重写 K-Means + 2-opt + 经验学习逻辑
2. **Excel 解析后端完成** — 前端只负责选择文件和显示预览，解析逻辑在 Java 端用 Apache POI
3. **打印功能保持新窗口白底方案** — 原系统方案验证有效，Vue 中用 `window.open()` + `document.write()` 实现
4. **高德地图 API 调用放后端** — 地址解析批量调用，结果缓存到 leaders 表
5. **深色主题保留** — Element Plus 支持暗黑模式，沿用原系统深色风格

## 九、新旧系统对比

| 维度 | 旧系统 | 新系统 |
|------|--------|--------|
| 前端 | 原生 HTML + JS，单文件 17000 行 | Vue 3 + TypeScript，按模块拆分 50+ 文件 |
| 状态管理 | localStorage 直接读写 | Pinia + API 请求 |
| 数据存储 | 浏览器 localStorage | MySQL 8.0 |
| 后端 | 可选 Node.js 多用户服务 | Spring Boot 必要服务 |
| 类型安全 | 无 | TypeScript（前端）+ Java（后端）全覆盖 |
| 模块化 | 所有函数全局作用域 | Modulith 模块化，编译时边界检查 |
| 部署 | 双击 index.html | Nginx + java -jar |
| 多用户 | 可选 Token，粗粒度 | Spring Security + JWT，细粒度权限 |
