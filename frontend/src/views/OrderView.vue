<!-- OrderView.vue - 订单处理页面（阶段2实现：导入订单、匹配团长、确认配送） -->
<template>
  <div class="page-content">
    <div class="card">
      <EmptyState
        title="订单处理"
        description="阶段2实现：导入订单、匹配团长、确认配送"
        :icon="ShoppingCart"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ShoppingCart } from '@element-plus/icons-vue'
import EmptyState from '@/components/common/EmptyState.vue'
</script>
