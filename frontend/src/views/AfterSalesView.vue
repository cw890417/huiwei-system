<!-- AfterSalesView.vue - 售后管理页面（阶段4实现：售后登记、库存调整） -->
<template>
  <div class="page-content">
    <div class="card">
      <EmptyState
        title="售后管理"
        description="阶段4实现：售后登记、库存调整"
        :icon="Warning"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { Warning } from '@element-plus/icons-vue'
import EmptyState from '@/components/common/EmptyState.vue'
</script>
