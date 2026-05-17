/**
 * @fileoverview 菜单树全局状态 Store
 *
 * 加载当前用户可见的菜单树，供侧边栏、面包屑、标签栏共用。
 * 菜单树从 /api/v1/menus/user 获取，数据来源于后端 menus 表。
 */

import { defineStore } from 'pinia'
import { ref } from 'vue'
import { menuApi } from '@/api/menu'
import type { MenuNode } from '@/types/menu'

export const useMenuStore = defineStore('menu', () => {
  /** 当前用户可见的菜单树 */
  const menuTree = ref<MenuNode[]>([])
  /** 是否已加载 */
  const loaded = ref(false)

  /** 加载菜单树（幂等，已加载则跳过） */
  async function fetchMenuTree() {
    if (loaded.value) return
    try {
      menuTree.value = await menuApi.userMenus()
      loaded.value = true
    } catch {
      menuTree.value = []
    }
  }

  return { menuTree, loaded, fetchMenuTree }
})
