<!--
  EmptyState.vue - 统一的空状态/占位页面组件
  用于未开发完成的页面或数据为空的场景
-->
<template>
  <div class="empty-state">
    <!-- 圆形图标容器 -->
    <div class="empty-state__icon">
      <component :is="icon" v-if="icon" :size="32" />
      <el-icon v-else :size="32"><Warning /></el-icon>
    </div>
    <!-- 主标题 -->
    <h3 class="empty-state__title">{{ title }}</h3>
    <!-- 副描述 -->
    <p v-if="description" class="empty-state__desc">{{ description }}</p>
  </div>
</template>

<script setup lang="ts">
/**
 * EmptyState 空状态组件
 *
 * 用于展示暂无数据或功能尚未开发的占位状态。
 * 视觉风格：居中布局、灰色圆形图标容器、主副文字。
 *
 * 使用示例：
 * <EmptyState title="库存管理" description="Phase 2 开发中" />
 */
defineProps<{
  title: string
  description?: string
  icon?: any
}>()
</script>

<style scoped>
/* 居中容器 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 32px;
  color: #9ca3af;
}

/* 圆形图标容器 */
.empty-state__icon {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  background: #f3f4f6;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
  margin-bottom: 20px;
}

/* 主标题 */
.empty-state__title {
  font-size: 18px;
  font-weight: 600;
  color: #6b7280;
  margin-bottom: 8px;
}

/* 副描述 */
.empty-state__desc {
  font-size: 14px;
  color: #9ca3af;
}
</style>
