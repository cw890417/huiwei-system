<!--
  AppHeader.vue - 顶部导航栏组件
  参考 reliant-inventory-pro 设计：
  - h-16 (64px) 白色背景 底边线
  - 左侧：页面标题
  - 右侧：通知图标 + 用户下拉菜单
-->
<template>
  <header class="app-header">
    <!-- 左侧：页面标题 -->
    <div class="app-header__left">
      <h1 class="app-header__title">{{ pageTitle }}</h1>
    </div>

    <!-- 右侧：操作图标 + 用户 -->
    <div class="app-header__right">
      <!-- 通知铃铛图标 -->
      <button class="app-header__icon-btn" title="通知">
        <el-icon :size="20"><Bell /></el-icon>
      </button>

      <!-- 用户下拉菜单 -->
      <el-dropdown trigger="click" @command="handleCommand">
        <button class="app-header__user-btn">
          <img class="app-header__avatar" :src="avatarUrl" alt="用户头像" />
          <span class="app-header__username">{{ userName }}</span>
          <el-icon :size="16" class="app-header__chevron"><ArrowDown /></el-icon>
        </button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">
              <el-icon><User /></el-icon>
              个人信息
            </el-dropdown-item>
            <el-dropdown-item command="logout" divided>
              <el-icon><SwitchButton /></el-icon>
              退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

/**
 * 页面标题映射表
 * 根据当前路由名称显示对应的中文页面标题
 */
const titleMap: Record<string, string> = {
  Dashboard: '工作台',
  Inventory: '库存管理',
  Leaders: '团长信息',
  Orders: '订单处理',
  Products: '商品管理',
  Packing: '打包清单',
  Shipping: '物流配送',
  Finance: '财务中心',
  History: '历史查询',
  AfterSales: '售后管理',
  Dict: '码值管理'
}

/** 当前页面标题 */
const pageTitle = computed(() => {
  return titleMap[route.name as string] || '回为数据'
})

/** 从 localStorage 获取用户名 */
const userName = computed(() => {
  try {
    const u = JSON.parse(localStorage.getItem('user') || '{}')
    return u.realName || '管理员'
  } catch { return '管理员' }
})

/** DiceBear 头像 */
const avatarUrl = computed(() => {
  return `https://api.dicebear.com/9.x/avataaars/svg?seed=${encodeURIComponent(userName.value)}`
})

/** 下拉菜单命令处理 */
function handleCommand(cmd: string) {
  if (cmd === 'logout') {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    router.push('/login')
  } else if (cmd === 'profile') {
    // 个人信息暂未实现
  }
}
</script>

<style scoped>
/* ===== 顶栏容器 ===== */
.app-header {
  height: 64px;
  background: #ffffff;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
  flex-shrink: 0;
}

/* ===== 左侧标题 ===== */
.app-header__title {
  font-size: 18px;
  font-weight: 600;
  color: #111827;
}

/* ===== 右侧操作区 ===== */
.app-header__right {
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 图标按钮 */
.app-header__icon-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  border: none;
  background: transparent;
  color: #6b7280;
  cursor: pointer;
  transition: all 150ms ease;
}

.app-header__icon-btn:hover {
  background: #f3f4f6;
  color: #2563eb;
}

/* 用户按钮 */
.app-header__user-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 12px 4px 4px;
  border-radius: 9999px;
  border: none;
  background: transparent;
  cursor: pointer;
  transition: all 150ms ease;
}

.app-header__user-btn:hover {
  background: #f3f4f6;
}

/* 用户头像 */
.app-header__avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
}

/* 用户名 */
.app-header__username {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
}

/* 下拉箭头 */
.app-header__chevron {
  color: #9ca3af;
}
</style>
