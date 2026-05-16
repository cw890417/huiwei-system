<!-- PackingView.vue - 打包清单页面（阶段3实现：打包单生成、延期、打印） -->
<template>
  <div class="page-content">
    <div class="card">
      <EmptyState
        title="打包清单"
        description="阶段3实现：打包单生成、延期、打印"
        :icon="Document"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { Document } from '@element-plus/icons-vue'
import EmptyState from '@/components/common/EmptyState.vue'
</script>
