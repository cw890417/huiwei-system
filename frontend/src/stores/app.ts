/**
 * @fileoverview 应用全局状态 Store
 *
 * 管理侧边栏折叠/展开状态，供 AppSidebar 和 AppHeader 中的折叠按钮共享。
 */

import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  /** 侧边栏折叠状态，默认展开 */
  const sidebarCollapsed = ref(false)

  /** 切换折叠状态 */
  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  return { sidebarCollapsed, toggleSidebar }
})
