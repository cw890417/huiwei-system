<!-- InventoryView.vue - 库存管理页面（阶段2实现：导入库存、查看、扣库存） -->
<template>
  <div class="page-content">
    <div class="card">
      <EmptyState
        title="库存管理"
        description="阶段2实现：导入库存、查看、扣库存"
        :icon="Box"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { Box } from '@element-plus/icons-vue'
import EmptyState from '@/components/common/EmptyState.vue'
</script>
