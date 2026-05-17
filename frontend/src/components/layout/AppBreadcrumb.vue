<!--
  AppBreadcrumb.vue - 面包屑导航组件

  根据当前路由 path 在菜单树中查找，生成祖先链面包屑。
  使用 / 分隔各级，最后一级不可点击，前面各级可点击跳转。
-->
<template>
  <nav class="breadcrumb" v-if="items.length > 0">
    <template v-for="(item, index) in items" :key="index">
      <span v-if="index > 0" class="breadcrumb__sep">/</span>
      <router-link
        v-if="item.path && index < items.length - 1"
        :to="item.path"
        class="breadcrumb__link"
      >{{ item.name }}</router-link>
      <span v-else class="breadcrumb__current">{{ item.name }}</span>
    </template>
  </nav>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useMenuStore } from '@/stores/menu'
import { findBreadcrumb } from '@/utils/menu'

const route = useRoute()
const menuStore = useMenuStore()

const items = computed(() => {
  return findBreadcrumb(menuStore.menuTree, route.path)
})
</script>

<style scoped>
.breadcrumb {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #9ca3af;
  overflow: hidden;
  white-space: nowrap;
}

.breadcrumb__sep {
  color: #d1d5db;
  flex-shrink: 0;
}

.breadcrumb__link {
  color: #6b7280;
  text-decoration: none;
  transition: color 0.15s;
  flex-shrink: 0;
}

.breadcrumb__link:hover {
  color: #646cff;
}

.breadcrumb__current {
  color: #111827;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>
