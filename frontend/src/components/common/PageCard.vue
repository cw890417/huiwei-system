<!--
  PageCard.vue - 统一的页面卡片容器组件
  提供一致的页面布局：标题区 + 操作区 + 内容插槽
  所有业务页面使用此组件包裹，保证视觉一致性
-->
<template>
  <div class="page-card">
    <!-- 卡片头部：左侧标题+副标题，右侧操作按钮插槽 -->
    <div v-if="$slots.header || title" class="page-card__header">
      <div class="page-card__titles">
        <h2 v-if="title" class="page-card__title">{{ title }}</h2>
        <p v-if="subtitle" class="page-card__subtitle">{{ subtitle }}</p>
      </div>
      <div v-if="$slots.actions" class="page-card__actions">
        <slot name="actions" />
      </div>
    </div>
    <!-- 筛选区插槽 -->
    <div v-if="$slots.filters" class="page-card__filters">
      <slot name="filters" />
    </div>
    <!-- 主体内容插槽 -->
    <slot />
  </div>
</template>

<script setup lang="ts">
/**
 * PageCard 页面卡片组件
 *
 * 提供统一的页面容器外观：
 * - 白底、16px 圆角、轻阴影、灰边框
 * - 支持标题、副标题、操作按钮区、筛选区、主体内容 五个插槽
 *
 * 使用示例：
 * <PageCard title="团长管理" subtitle="管理所有团长信息">
 *   <template #actions><el-button>操作</el-button></template>
 *   <template #filters><el-input placeholder="搜索" /></template>
 *   <!-- 主体内容 -->
 * </PageCard>
 */
defineProps<{
  title?: string
  subtitle?: string
}>()
</script>

<style scoped>
/* 卡片容器 */
.page-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 32px;
  border: 1px solid #e5e7eb;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
}

/* 头部区域：flex 左右布局 */
.page-card__header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
}

/* 标题样式 */
.page-card__title {
  font-size: 20px;
  font-weight: 700;
  color: #111827;
}

/* 副标题 */
.page-card__subtitle {
  font-size: 14px;
  color: #6b7280;
  margin-top: 4px;
}

/* 操作按钮区 */
.page-card__actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

/* 筛选区 */
.page-card__filters {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  align-items: center;
}
</style>
