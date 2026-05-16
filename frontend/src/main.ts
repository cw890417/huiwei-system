/**
 * @fileoverview 应用入口文件
 *
 * 职责：Vue 3 应用的启动入口，负责：
 * 1. 创建 Vue 应用实例
 * 2. 注册全局插件：Pinia（状态管理）、Vue Router（路由）、Element Plus（UI 组件库）
 * 3. 注册所有 Element Plus 图标组件为全局组件
 * 4. 配置 Element Plus 的中文语言包
 * 5. 导入全局样式
 * 6. 挂载应用到 DOM 的 #app 节点
 *
 * 这是整个前端应用的起点，Vite 以本文件为入口进行构建。
 */

import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
// Element Plus 基础样式（变量、reset、组件样式）
import 'element-plus/dist/index.css'
// Element Plus 暗黑模式 CSS 变量（支持 <html class="dark"> 切换主题）
import 'element-plus/theme-chalk/dark/css-vars.css'
// 自定义主题令牌（覆盖 Element Plus 默认 CSS 变量）
import './assets/theme.css'
// 按需导入所有 Element Plus 图标
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
// Element Plus 中文本地化语言包
import zhCn from 'element-plus/es/locale/lang/zh-cn'

// 根组件（包含全局布局、路由出口等）
import App from './App.vue'
// Vue Router 路由实例
import router from './router'
// 全局自定义样式（组件覆盖、工具类）
import './assets/main.css'

/**
 * 创建 Vue 3 应用实例
 * createApp 接受根组件作为参数，返回一个应用实例对象
 */
const app = createApp(App)

/**
 * 安装 Pinia 状态管理
 *
 * Pinia 是 Vue 3 官方推荐的状态管理库，替代 Vuex。
 * createPinia() 创建一个新的 Pinia 实例，
 * 通过 app.use() 注册后，所有组件都可以通过 useXxxStore() 访问状态。
 * 注册顺序：Pinia 需要在 Router 之前注册，因为 Store 可能在路由守卫中使用。
 */
app.use(createPinia())

/**
 * 安装 Vue Router
 *
 * 注册路由器实例，全局注入 $router 和 $route 对象，
 * 使所有组件都能使用 useRouter() 和 useRoute() 进行导航。
 */
app.use(router)

/**
 * 安装 Element Plus UI 组件库
 *
 * 第二个参数配置项：
 * - locale: zhCn —— 将 Element Plus 所有内置文本（分页、日期选择器等）
 *   设置为中文显示，如"共 X 条"、"确定"、"取消"等
 *
 * 安装后，所有 Element Plus 组件（el-button、el-table 等）都可以直接在模板中使用。
 */
app.use(ElementPlus, { locale: zhCn })

/**
 * 批量注册 Element Plus 图标为全局组件
 *
 * @element-plus/icons-vue 暴露了所有图标组件（数百个），
 * 通过遍历 Object.entries 将每个图标以 key 为组件名注册到全局。
 *
 * 示例：
 * import * as Icons from '@element-plus/icons-vue'
 * // Icons = { Edit: EditComponent, Delete: DeleteComponent, ... }
 * // 注册后模板中可直接使用 <Edit />、<Delete />
 *
 * 优点：无需在每个组件中手动 import 所需的图标
 * 缺点：会注册所有图标组件（包括未使用的），略微增加内存占用，
 *       对于中型项目影响可忽略不计
 */
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  // key 为图标组件的 PascalCase 名称（如 'Edit', 'Delete', 'Search'）
  // component 为对应的 Vue 组件对象
  app.component(key, component)
}

/**
 * 将 Vue 应用挂载到 DOM 上
 *
 * 查找 index.html 中 id 为 'app' 的 DOM 元素，
 * 将整个 Vue 应用渲染到该元素内部，替换其原有内容。
 *
 * 此时应用正式启动，路由开始匹配当前 URL，
 * 渲染对应的页面组件。
 */
app.mount('#app')
