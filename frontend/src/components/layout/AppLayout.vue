<!--
  AppLayout.vue - 应用整体布局组件

  布局结构：
  ┌──────────┬─────────────────────────┐
  │ Sidebar  │  Header (折叠+面包屑+用户) │
  │          ├─────────────────────────│
  │          │  TabBar (多标签栏)        │
  │          ├─────────────────────────│
  │          │  Content (keep-alive)    │
  └──────────┴─────────────────────────┘
-->
<template>
  <div class="app-layout">
    <AppSidebar />
    <div class="app-layout__right">
      <AppHeader />
      <AppTabBar />
      <main class="app-layout__content">
        <router-view v-slot="{ Component }">
          <keep-alive :include="tabStore.cachedViewNames()">
            <component :is="Component" />
          </keep-alive>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useTabStore } from '@/stores/tabs'
import AppSidebar from './AppSidebar.vue'
import AppHeader from './AppHeader.vue'
import AppTabBar from './AppTabBar.vue'

const tabStore = useTabStore()
</script>

<style scoped>
/* 整体布局：flex 横向排列，占满视口高度 */
.app-layout {
  display: flex;
  height: 100vh;
  background: #f0f2f5;
}

/* 右侧区域：flex 列布局 */
.app-layout__right {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

/* 主内容区：flex 列，约束子页面高度，滚动由内部 card 接管 */
.app-layout__content {
  flex: 1;
  overflow: hidden;
  padding: 24px;
  display: flex;
  flex-direction: column;
}

/* 页面切换过渡动画 */
.page-fade-enter-active,
.page-fade-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.page-fade-enter-from {
  opacity: 0;
  transform: translateY(8px);
}

.page-fade-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}
</style>
