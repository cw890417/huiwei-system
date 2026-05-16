<!-- HistoryView.vue - 历史查询页面（阶段4实现：历史订单、配送、归档） -->
<template>
  <div class="page-content">
    <div class="card">
      <EmptyState
        title="历史查询"
        description="阶段4实现：历史订单、配送、归档"
        :icon="Clock"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { Clock } from '@element-plus/icons-vue'
import EmptyState from '@/components/common/EmptyState.vue'
</script>
