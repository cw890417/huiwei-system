<!-- FinanceView.vue - 财务中心页面（阶段3实现：收支统计、收款、导出） -->
<template>
  <div class="page-content">
    <div class="card">
      <EmptyState
        title="财务中心"
        description="阶段3实现：收支统计、收款、导出"
        :icon="Money"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { Money } from '@element-plus/icons-vue'
import EmptyState from '@/components/common/EmptyState.vue'
</script>
