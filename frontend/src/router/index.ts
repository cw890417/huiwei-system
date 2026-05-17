/**
 * @fileoverview Vue Router 路由配置
 *
 * 职责：
 * 1. 定义所有前端路由（页面路径、路由名称、组件映射）
 * 2. 配置路由元信息（meta）用于权限控制和页面标记
 * 3. 实现全局导航守卫（beforeEach），在每次路由切换前进行权限校验
 *
 * 路由设计：
 * - /login：登录页，不需要认证，独立于主布局之外
 * - /：主布局路由，包含 AppLayout 组件（侧边栏 + 顶栏 + 内容区）
 *   所有子路由（dashboard、inventory、leaders 等）都嵌入在主布局的
 *   <router-view> 中渲染，实现 SPA 内页切换
 *
 * 路由懒加载：
 * 所有页面组件都使用动态 import()，Vite 会将每个页面打包为独立的 chunk，
 * 只有当用户访问该路由时才会加载对应的 JS 文件，减少首屏加载时间。
 */

import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

/**
 * 路由配置表
 *
 * 每个路由对象的字段说明：
 * - path: 浏览器地址栏中的路径
 * - name: 路由名称，用于编程式导航（router.push({ name: 'Dashboard' })）
 * - component: 该路由对应的 Vue 组件，使用动态 import 实现懒加载
 * - meta: 元信息对象，用于携带额外数据（如权限标识 requiresAuth）
 * - redirect: 重定向，访问父路由时自动跳转到指定子路由
 * - children: 子路由数组，嵌套在父路由的 <router-view> 中渲染
 */
const routes: RouteRecordRaw[] = [
  /**
   * 登录页路由
   *
   * requiresAuth: false —— 标记为不需要认证的页面，
   * 导航守卫看到此标记会放行，不会触发登录检查。
   */
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginView.vue'),
    meta: { requiresAuth: false }
  },

  /**
   * 主应用路由（需要认证）
   *
   * requiresAuth: true —— 标记为需要认证的页面，
   * 导航守卫看到此标记且用户未登录时，会重定向到 /login。
   *
   * redirect: '/dashboard' —— 当用户访问根路径 '/' 时，
   * 自动重定向到 /dashboard，确保用户看到的是仪表盘而非空白页。
   *
   * AppLayout 组件内部包含 <router-view>，子路由的组件会渲染在其中。
   */
  {
    path: '/',
    component: () => import('@/components/layout/AppLayout.vue'),
    meta: { requiresAuth: true },
    redirect: '/dashboard',  // 访问 / 时自动跳转到仪表盘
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
      { path: 'aftersales', name: 'AfterSales', component: () => import('@/views/AfterSalesView.vue') },
      { path: 'system/dict', name: 'Dict', component: () => import('@/views/DictView.vue') },
      { path: 'system/tenants', name: 'Tenants', component: () => import('@/views/system/TenantView.vue') },
      { path: 'system/users', name: 'Users', component: () => import('@/views/system/UserView.vue') },
      { path: 'system/roles', name: 'Roles', component: () => import('@/views/system/RoleView.vue') }
    ]
  }
]

/**
 * 创建路由实例
 *
 * createWebHistory() 使用 HTML5 History API 模式：
 * - URL 是干净的（没有 # 符号），如 /dashboard
 * - 需要服务端配置 fallback，将所有路径指向 index.html，
 *   否则用户直接访问 /dashboard 会收到 404
 */
const router = createRouter({
  history: createWebHistory(),
  routes
})

/**
 * ========================
 * 全局前置导航守卫（beforeEach）
 * ========================
 *
 * 触发时机：每次路由切换之前（包括首次加载和后续跳转），
 * 在目标路由的组件渲染之前执行。
 *
 * 参数说明：
 * - to: 目标路由对象（RouteLocationNormalized），包含 path、meta 等信息
 * - from: 来源路由对象（当前所在路由，首次加载时为 /login 的初始值）
 *
 * 返回值约定：
 * - 返回 undefined 或不返回：放行，正常导航到目标路由
 * - 返回一个路径字符串 '/login'：重定向到该路径
 * - 返回 false：取消导航
 *
 * 认证校验逻辑（状态机式设计）：
 *
 * 第一步：获取 token
 *   - 从 localStorage 读取 'token' 键的值
 *   - token 不存在 → 未登录
 *   - token 存在但值为 'temp-token'（项目中用于临时展示的硬编码占位令牌）
 *     → 视为未登录
 *   - token 存在且非 'temp-token' → 已登录
 *
 * 第二步：未登录 + 要访问需要认证的页面 → 重定向到登录页
 *   条件：to.meta.requiresAuth !== false（不等于 false，即未显式标记为不需要认证）
 *         且 isAuthenticated 为 false
 *   结果：返回 '/login'，浏览器 URL 变为 /login，渲染登录页
 *
 * 第三步：已登录 + 要访问登录页 → 重定向到仪表盘
 *   条件：to.path === '/login' 且 isAuthenticated 为 true
 *   结果：返回 '/dashboard'，用户已登录时访问 /login 自动跳转到主页
 *   这避免了用户登录后手动输入 /login 又看到登录页的情况
 *
 * 第四步：其他情况 → 正常放行
 *   - 已登录访问需认证页面：放行
 *   - 未登录访问登录页：放行
 *
 * 安全考虑：
 * - 前端路由守卫是一种 UX 层面的防护，防止用户看到不该看的页面
 * - 真正的安全由后端 API 的身份认证中间件保障，
 *   即使前端绕过守卫，后端仍会返回 401
 * - temp-token 判断用于开发/演示场景，生产环境中应移除
 */
router.beforeEach((to) => {
  // 从 localStorage 获取 token
  const token = localStorage.getItem('token')
  // 判断是否真正已登录：token 存在 且 不是临时占位 token
  const isAuthenticated = token && token !== 'temp-token'

  // 情况一：目标页面需要认证（meta.requiresAuth 不是 false），但用户未登录
  // 重定向到登录页
  if (to.meta.requiresAuth !== false && !isAuthenticated) {
    return '/login'
  }

  // 情况二：用户已登录但要访问登录页
  // 重定向到仪表盘（避免已登录用户看到登录页）
  if (to.path === '/login' && isAuthenticated) {
    return '/dashboard'
  }

  // 情况三：其他情况正常放行
  // 隐式返回 undefined，Vue Router 继续导航
})

export default router
