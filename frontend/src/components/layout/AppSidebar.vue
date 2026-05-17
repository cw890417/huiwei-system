<!--
  AppSidebar.vue - 可折叠侧边栏组件
  折叠状态由 useAppStore 共享，菜单数据由 useMenuStore 提供
-->
<template>
  <aside :class="['sidebar', { 'sidebar--collapsed': appStore.sidebarCollapsed }]">
    <!-- 品牌标识区域 -->
    <div class="sidebar__brand">
      <div class="sidebar__brand-icon">
        <el-icon :size="24"><Grid /></el-icon>
      </div>
      <div class="sidebar__brand-text" v-show="!appStore.sidebarCollapsed">
        <span class="sidebar__brand-title">回为数据</span>
        <span class="sidebar__brand-sub">数据处理平台</span>
      </div>
    </div>

    <!-- 导航菜单 -->
    <nav class="sidebar__nav">
      <SidebarMenuItem
        v-for="item in menuStore.menuTree"
        :key="item.id"
        :item="item"
        :collapsed="appStore.sidebarCollapsed"
        :current-path="route.path"
      />
    </nav>
  </aside>
</template>

<script setup lang="ts">
import { useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { useMenuStore } from '@/stores/menu'
import SidebarMenuItem from './SidebarMenuItem.vue'

const route = useRoute()
const appStore = useAppStore()
const menuStore = useMenuStore()

// 触发菜单加载
menuStore.fetchMenuTree()
</script>

<style scoped>
/* ===== 侧边栏容器 ===== */
.sidebar {
  width: 220px;
  min-height: 100vh;
  background: #fafbfc;
  border-right: 1px solid #e8eaed;
  display: flex;
  flex-direction: column;
  padding: 20px 12px;
  transition: width 300ms ease;
  flex-shrink: 0;
}

/* 收起状态 */
.sidebar--collapsed {
  width: 64px;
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
  border-radius: 8px;
  background: linear-gradient(135deg, #646cff, #7c3aed);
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
  padding: 10px 16px;
  border-radius: 8px;
  color: #595959;
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  transition: all 150ms ease;
  white-space: nowrap;
  overflow: hidden;
}

.sidebar--collapsed .sidebar__nav-item {
  justify-content: center;
  padding: 10px;
}

.sidebar__nav-item:hover {
  background: #f5f5ff;
  color: #4c4fbf;
}

/* 激活态：左侧描边 + 浅色底（Soybean Admin 风格） */
.sidebar__nav-item--active,
.sidebar__nav-item--active:hover {
  background: #f0f0ff;
  color: #646cff;
  box-shadow: inset 3px 0 0 #646cff;
  font-weight: 600;
}

.sidebar__nav-label {
  transition: opacity 300ms ease;
}
</style>
