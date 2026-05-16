<!--
  AppSidebar.vue - 可折叠侧边栏组件
  参考 reliant-inventory-pro 设计：
  - 展开 256px，收起 80px，transition-all duration-300
  - 品牌区 + 导航菜单 + 底部用户区
  - 激活项：bg-blue-600 text-white rounded-xl shadow-lg
-->
<template>
  <aside :class="['sidebar', { 'sidebar--collapsed': collapsed }]">
    <!-- 品牌标识区域 -->
    <div class="sidebar__brand">
      <div class="sidebar__brand-icon">
        <el-icon :size="24"><Grid /></el-icon>
      </div>
      <div class="sidebar__brand-text" v-show="!collapsed">
        <span class="sidebar__brand-title">回为数据</span>
        <span class="sidebar__brand-sub">数据处理平台</span>
      </div>
    </div>

    <!-- 收起/展开切换按钮 -->
    <button class="sidebar__toggle" @click="collapsed = !collapsed">
      <el-icon :size="20"><Fold v-if="!collapsed" /><Expand v-else /></el-icon>
    </button>

    <!-- 导航菜单 -->
    <nav class="sidebar__nav">
      <router-link
        v-for="item in navItems"
        :key="item.path"
        :to="item.path"
        v-show="!item.adminOnly || isPlatformAdmin"
        :class="['sidebar__nav-item', { 'sidebar__nav-item--active': isActive(item.path) }]"
      >
        <el-icon :size="20"><component :is="item.icon" /></el-icon>
        <span class="sidebar__nav-label" v-show="!collapsed">{{ item.label }}</span>
      </router-link>
    </nav>

    <!-- 底部用户区域 -->
    <div class="sidebar__user">
      <img
        class="sidebar__avatar"
        :src="avatarUrl"
        alt="用户头像"
      />
      <div class="sidebar__user-info" v-show="!collapsed">
        <span class="sidebar__user-name">{{ userName }}</span>
        <span class="sidebar__user-role">{{ userRole }}</span>
      </div>
      <!-- 退出按钮 -->
      <button
        v-show="!collapsed"
        class="sidebar__logout"
        title="退出登录"
        @click="handleLogout"
      >
        <el-icon :size="18"><SwitchButton /></el-icon>
      </button>
    </div>
  </aside>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

/** 判断当前用户是否为平台管理员（role === 'admin'），用于控制管理员专属菜单的可见性 */
const isPlatformAdmin = computed(() => {
  try {
    const u = JSON.parse(localStorage.getItem('user') || '{}')
    return u.role === 'admin'
  } catch { return false }
})

const route = useRoute()
const router = useRouter()

/** 侧边栏收起/展开状态 */
const collapsed = ref(false)

/** 导航菜单项配置 */
const navItems = [
  { path: '/dashboard', icon: 'DataAnalysis', label: '工作台' },
  { path: '/inventory', icon: 'Box', label: '库存管理' },
  { path: '/leaders', icon: 'User', label: '团长信息' },
  { path: '/orders', icon: 'ShoppingCart', label: '订单处理' },
  { path: '/products', icon: 'PriceTag', label: '商品管理' },
  { path: '/packing', icon: 'Document', label: '打包清单' },
  { path: '/shipping', icon: 'Van', label: '物流配送' },
  { path: '/finance', icon: 'Money', label: '财务中心' },
  { path: '/history', icon: 'Clock', label: '历史查询' },
  { path: '/aftersales', icon: 'Warning', label: '售后管理' },
  { path: '/dict', icon: 'Setting', label: '码值管理' },
  { path: '/users', icon: 'UserFilled', label: '用户管理' },
  { path: '/roles', icon: 'Avatar', label: '角色管理' },
  { path: '/tenants', icon: 'OfficeBuilding', label: '公司管理', adminOnly: true }
]

/** 判断当前路由是否激活 */
function isActive(path: string) {
  return route.path === path || (path !== '/dashboard' && route.path.startsWith(path))
}

/** 从 localStorage 解析用户名 */
const userName = computed(() => {
  try {
    const u = JSON.parse(localStorage.getItem('user') || '{}')
    return u.realName || '管理员'
  } catch { return '管理员' }
})

/** 用户角色 */
const userRole = computed(() => {
  try {
    const u = JSON.parse(localStorage.getItem('user') || '{}')
    return u.role || '管理员'
  } catch { return '管理员' }
})

/** 头像 URL（使用 DiceBear Avataaars 生成随机头像） */
const avatarUrl = computed(() => {
  const name = userName.value
  return `https://api.dicebear.com/9.x/avataaars/svg?seed=${encodeURIComponent(name)}`
})

/** 退出登录 */
function handleLogout() {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  router.push('/login')
}
</script>

<style scoped>
/* ===== 侧边栏容器 ===== */
.sidebar {
  width: 256px;
  min-height: 100vh;
  background: #ffffff;
  border-right: 1px solid #e5e7eb;
  display: flex;
  flex-direction: column;
  padding: 20px 12px;
  transition: width 300ms ease;
  flex-shrink: 0;
}

/* 收起状态 */
.sidebar--collapsed {
  width: 80px;
  padding: 20px 8px;
}

/* ===== 品牌区 ===== */
.sidebar__brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 12px;
  margin-bottom: 8px;
}

.sidebar__brand-icon {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: linear-gradient(135deg, #2563eb, #7c3aed);
  color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.sidebar__brand-text {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  white-space: nowrap;
}

.sidebar__brand-title {
  font-size: 16px;
  font-weight: 700;
  color: #111827;
  letter-spacing: -0.02em;
}

.sidebar__brand-sub {
  font-size: 10px;
  font-weight: 600;
  color: #9ca3af;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  margin-top: 1px;
}

/* ===== 折叠切换按钮 ===== */
.sidebar__toggle {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
  background: #ffffff;
  color: #9ca3af;
  cursor: pointer;
  margin: 0 0 16px 12px;
  transition: all 150ms ease;
}

.sidebar--collapsed .sidebar__toggle {
  margin: 0 auto 16px;
}

.sidebar__toggle:hover {
  background: #f3f4f6;
  color: #6b7280;
}

/* ===== 导航菜单 ===== */
.sidebar__nav {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
  overflow-y: auto;
}

/* 导航项 */
.sidebar__nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 12px;
  color: #6b7280;
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  transition: all 150ms ease;
  white-space: nowrap;
  overflow: hidden;
}

.sidebar--collapsed .sidebar__nav-item {
  justify-content: center;
  padding: 12px;
}

.sidebar__nav-item:hover {
  background: #f3f4f6;
  color: #374151;
}

/* 激活态 */
.sidebar__nav-item--active,
.sidebar__nav-item--active:hover {
  background: #2563eb;
  color: #ffffff;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.3);
}

.sidebar__nav-label {
  transition: opacity 300ms ease;
}

/* ===== 底部用户区 ===== */
.sidebar__user {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  margin-top: auto;
  border-top: 1px solid #f3f4f6;
}

.sidebar--collapsed .sidebar__user {
  justify-content: center;
}

.sidebar__avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  border: 2px solid #ffffff;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  flex-shrink: 0;
}

.sidebar__user-info {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  flex: 1;
}

.sidebar__user-name {
  font-size: 13px;
  font-weight: 600;
  color: #111827;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.sidebar__user-role {
  font-size: 11px;
  color: #9ca3af;
  white-space: nowrap;
}

.sidebar__logout {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 8px;
  border: none;
  background: transparent;
  color: #9ca3af;
  cursor: pointer;
  transition: all 150ms ease;
  flex-shrink: 0;
}

.sidebar__logout:hover {
  background: #fef2f2;
  color: #ef4444;
}
</style>
