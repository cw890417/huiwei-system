<!--
  AppLayout.vue - 应用整体布局组件
  参考 reliant-inventory-pro 设计：
  - 全屏高度 flex 行：可折叠侧边栏 + 右侧（顶栏 + 内容区）
  - 侧边栏可折叠（256px ↔ 80px），过渡动画
  - 顶栏 64px 白色底边线
  - 内容区 p-8 overflow-y-auto
-->
<template>
  <div class="app-layout">
    <!-- 左侧可折叠导航栏 -->
    <AppSidebar />
    <!-- 右侧区域：顶栏 + 内容 -->
    <div class="app-layout__right">
      <!-- 顶部栏 -->
      <AppHeader />
      <!-- 主内容区 -->
      <main class="app-layout__content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import AppSidebar from './AppSidebar.vue'
import AppHeader from './AppHeader.vue'
</script>

<style scoped>
/* 整体布局：flex 横向排列，占满视口高度 */
.app-layout {
  display: flex;
  height: 100vh;
  background: #f7f9fb;
}

/* 右侧区域：flex 列布局 */
.app-layout__right {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

/* 主内容区：可滚动，统一内边距 */
.app-layout__content {
  flex: 1;
  overflow-y: auto;
  padding: 32px;
}
</style>
