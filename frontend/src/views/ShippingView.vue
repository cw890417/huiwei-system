<!-- ShippingView.vue - 物流配送页面（阶段3实现：手动排线、智能调度、打印） -->
<template>
  <div class="page-content">
    <div class="card">
      <EmptyState
        title="物流配送"
        description="阶段3实现：手动排线、智能调度、打印"
        :icon="Van"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { Van } from '@element-plus/icons-vue'
import EmptyState from '@/components/common/EmptyState.vue'
</script>
