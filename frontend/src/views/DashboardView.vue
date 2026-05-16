<!-- DashboardView.vue - 工作台/仪表盘页面（阶段5实现） -->
<template>
  <div class="page-content">
    <div class="card">
      <EmptyState
        title="工作台"
        description="仪表盘统计数据和流程进度将在阶段5实现"
        :icon="DataAnalysis"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { DataAnalysis } from '@element-plus/icons-vue'
import EmptyState from '@/components/common/EmptyState.vue'
</script>
