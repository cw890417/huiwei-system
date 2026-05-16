<!--
  SidebarMenuItem.vue - 递归菜单项组件
  根据是否有子节点渲染 router-link 或 el-sub-menu
-->
<template>
  <!-- 有子节点：渲染可展开的分组 -->
  <el-sub-menu v-if="item.children && item.children.length > 0" :index="String(item.id)">
    <template #title>
      <el-icon :size="20" v-if="item.icon"><component :is="item.icon" /></el-icon>
      <span>{{ item.name }}</span>
    </template>
    <SidebarMenuItem
      v-for="child in item.children"
      :key="child.id"
      :item="child"
      :collapsed="collapsed"
      :current-path="currentPath"
    />
  </el-sub-menu>

  <!-- 无子节点：渲染导航链接 -->
  <router-link
    v-else-if="item.path"
    :to="item.path"
    :class="['sidebar__nav-item', { 'sidebar__nav-item--active': isActive(item.path) }]"
  >
    <el-icon :size="20" v-if="item.icon"><component :is="item.icon" /></el-icon>
    <span class="sidebar__nav-label" v-show="!collapsed">{{ item.name }}</span>
  </router-link>
</template>

<script setup lang="ts">
import type { MenuNode } from '@/types/menu'

defineProps<{
  item: MenuNode
  collapsed: boolean
  currentPath: string
}>()

function isActive(path: string) {
  return window.location.hash === '#' + path ||
    (path !== '/dashboard' && window.location.hash.startsWith('#' + path))
}
</script>
