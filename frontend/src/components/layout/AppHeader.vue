<!--
  AppHeader.vue - 顶部导航栏组件

  左侧：[折叠按钮] + 面包屑导航
  右侧：通知图标 + 用户下拉菜单
-->
<template>
  <header class="app-header">
    <!-- 左侧：折叠按钮 + 面包屑 -->
    <div class="app-header__left">
      <button class="app-header__fold-btn" :title="foldTitle" @click="appStore.toggleSidebar()">
        <el-icon :size="18">
          <Fold v-if="!appStore.sidebarCollapsed" />
          <Expand v-else />
        </el-icon>
      </button>
      <AppBreadcrumb />
    </div>

    <!-- 右侧：通知 + 用户 -->
    <div class="app-header__right">
      <button class="app-header__icon-btn" title="通知">
        <el-icon :size="20"><Bell /></el-icon>
      </button>

      <el-dropdown trigger="click" @command="handleCommand">
        <button class="app-header__user-btn">
          <el-icon :size="20"><User /></el-icon>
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
import { useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import AppBreadcrumb from './AppBreadcrumb.vue'

const router = useRouter()
const appStore = useAppStore()

const foldTitle = computed(() =>
  appStore.sidebarCollapsed ? '展开菜单' : '收起菜单'
)

const userName = computed(() => {
  try {
    const u = JSON.parse(localStorage.getItem('user') || '{}')
    return u.realName || '管理员'
  } catch { return '管理员' }
})

function handleCommand(cmd: string) {
  if (cmd === 'logout') {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    router.push('/login')
  }
}
</script>

<style scoped>
/* ===== 顶栏容器 ===== */
.app-header {
  height: 56px;
  background: #fafbfc;
  border-bottom: 1px solid #e8eaed;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  flex-shrink: 0;
}

/* ===== 左侧：折叠按钮 + 面包屑 ===== */
.app-header__left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  min-width: 0;
}

.app-header__fold-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 8px;
  border: 1px solid #e8eaed;
  background: #fafbfc;
  color: #9ca3af;
  cursor: pointer;
  flex-shrink: 0;
  transition: all 150ms ease;
}

.app-header__fold-btn:hover {
  background: #f3f4f6;
  color: #6b7280;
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
  width: 36px;
  height: 36px;
  border-radius: 8px;
  border: none;
  background: transparent;
  color: #6b7280;
  cursor: pointer;
  transition: all 150ms ease;
}

.app-header__icon-btn:hover {
  background: #f0f0ff;
  color: #646cff;
}

/* 用户按钮 */
.app-header__user-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 12px 4px 4px;
  border-radius: 8px;
  border: none;
  background: transparent;
  cursor: pointer;
  transition: all 150ms ease;
}

.app-header__user-btn:hover {
  background: #f0f0ff;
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
