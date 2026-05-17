/**
 * @fileoverview 多标签页状态 Store
 *
 * 管理已打开的页面标签列表、激活状态、固定标签、localStorage 持久化。
 *
 * 标签操作规则：
 * - 首页（/dashboard）始终存在，不可关闭
 * - 固定标签不可关闭，直到取消固定
 * - 关闭激活标签后自动切换到右侧/左侧/首页
 * - 标签列表和固定列表持久化到 localStorage
 */

import { defineStore } from 'pinia'
import { ref, watch } from 'vue'
import { useRouter } from 'vue-router'

/** 单个标签 */
export interface Tab {
  /** 路由路径，如 '/system/users' */
  path: string
  /** 显示标题 */
  title: string
}

/** localStorage 持久化的 key */
const STORAGE_KEY = 'app-tabs'

/** 首页路径 */
const HOME_PATH = '/dashboard'

/** localStorage 持久化结构 */
interface PersistedTabState {
  tabs: Tab[]
  pinnedPaths: string[]
  activeTab: string
}

/**
 * 路由路径到 Vue 组件 name 的映射
 * keep-alive 的 include 依赖组件的 name 选项匹配
 */
const PATH_TO_COMPONENT_NAME: Record<string, string> = {
  '/dashboard': 'Dashboard',
  '/inventory': 'Inventory',
  '/leaders': 'Leaders',
  '/orders': 'Orders',
  '/products': 'Products',
  '/packing': 'Packing',
  '/shipping': 'Shipping',
  '/finance': 'Finance',
  '/history': 'History',
  '/aftersales': 'AfterSales',
  '/system/dict': 'Dict',
  '/system/tenants': 'Tenants',
  '/system/users': 'Users',
  '/system/roles': 'Roles'
}

/** 从 localStorage 恢复状态 */
function loadState(): PersistedTabState | null {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (!raw) return null
    return JSON.parse(raw)
  } catch {
    return null
  }
}

/** 保存状态到 localStorage */
function saveState(state: PersistedTabState) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(state))
}

export const useTabStore = defineStore('tabs', () => {
  const router = useRouter()

  // ========== State ==========

  /** 已打开的标签列表（有序，第一个为首页） */
  const tabs = ref<Tab[]>([])
  /** 当前激活标签的路径 */
  const activeTab = ref<string>(HOME_PATH)
  /** 已固定标签的路径列表 */
  const pinnedPaths = ref<string[]>([])

  // ========== Init: 从 localStorage 恢复 ==========

  const saved = loadState()
  if (saved) {
    // 恢复时过滤掉路由中已不存在的路径
    const validPaths = new Set(Object.keys(PATH_TO_COMPONENT_NAME))
    tabs.value = saved.tabs.filter(t => validPaths.has(t.path))
    pinnedPaths.value = saved.pinnedPaths.filter(p => validPaths.has(p))
    activeTab.value = validPaths.has(saved.activeTab) ? saved.activeTab : HOME_PATH
  }

  // 确保首页始终在第一位
  const hasHome = tabs.value.some(t => t.path === HOME_PATH)
  if (!hasHome) {
    tabs.value.unshift({ path: HOME_PATH, title: '工作台' })
  }

  // ========== Getters ==========

  /** 当前是否首页 */
  function isHome(path: string): boolean {
    return path === HOME_PATH
  }

  /** 是否已固定 */
  function isPinned(path: string): boolean {
    return pinnedPaths.value.includes(path)
  }

  /** 标签是否可关闭 */
  function isClosable(path: string): boolean {
    return !isHome(path) && !isPinned(path)
  }

  /** keep-alive 缓存的组件名列表 */
  function cachedViewNames(): string[] {
    return tabs.value
      .map(t => PATH_TO_COMPONENT_NAME[t.path])
      .filter(Boolean)
  }

  // ========== Actions ==========

  /** 打开或激活标签 */
  function openTab(path: string, title: string) {
    const existing = tabs.value.find(t => t.path === path)
    if (!existing) {
      tabs.value.push({ path, title })
    }
    activeTab.value = path
  }

  /** 关闭标签（固定标签和首页不可关闭） */
  function closeTab(path: string) {
    if (isHome(path) || isPinned(path)) return

    const idx = tabs.value.findIndex(t => t.path === path)
    if (idx === -1) return

    // 如果关闭的是当前激活标签，先切换到下一个
    if (activeTab.value === path) {
      // 优先切到右侧，否则左侧，否则首页
      const next = tabs.value[idx + 1] || tabs.value[idx - 1]
      activeTab.value = next ? next.path : HOME_PATH
      router.push(activeTab.value)
    }

    tabs.value.splice(idx, 1)
  }

  /** 固定标签 */
  function pinTab(path: string) {
    if (isHome(path)) return
    if (!pinnedPaths.value.includes(path)) {
      pinnedPaths.value.push(path)
    }
  }

  /** 取消固定 */
  function unpinTab(path: string) {
    pinnedPaths.value = pinnedPaths.value.filter(p => p !== path)
  }

  /** 关闭其它（保留当前 + 首页 + 固定标签） */
  function closeOthers(path: string) {
    tabs.value = tabs.value.filter(t =>
      t.path === path || isHome(t.path) || isPinned(t.path)
    )
    activeTab.value = path
    router.push(path)
  }

  /** 关闭左侧 */
  function closeLeft(path: string) {
    const idx = tabs.value.findIndex(t => t.path === path)
    if (idx === -1) return
    tabs.value = tabs.value.filter((t, i) =>
      i >= idx || isHome(t.path) || isPinned(t.path)
    )
    if (!tabs.value.some(t => t.path === activeTab.value)) {
      activeTab.value = path
      router.push(path)
    }
  }

  /** 关闭右侧 */
  function closeRight(path: string) {
    const idx = tabs.value.findIndex(t => t.path === path)
    if (idx === -1) return
    tabs.value = tabs.value.filter((t, i) =>
      i <= idx || isHome(t.path) || isPinned(t.path)
    )
    if (!tabs.value.some(t => t.path === activeTab.value)) {
      activeTab.value = path
      router.push(path)
    }
  }

  /** 关闭全部（保留首页 + 固定标签） */
  function closeAll() {
    tabs.value = tabs.value.filter(t => isHome(t.path) || isPinned(t.path))
    activeTab.value = HOME_PATH
    router.push(HOME_PATH)
  }

  /** 设置当前激活标签 */
  function setActive(path: string) {
    if (tabs.value.some(t => t.path === path)) {
      activeTab.value = path
    }
  }

  // ========== 持久化 ==========

  watch(
    [tabs, pinnedPaths, activeTab],
    () => {
      saveState({
        tabs: tabs.value,
        pinnedPaths: pinnedPaths.value,
        activeTab: activeTab.value
      })
    },
    { deep: true }
  )

  return {
    tabs, activeTab, pinnedPaths,
    isHome, isPinned, isClosable, cachedViewNames,
    openTab, closeTab, pinTab, unpinTab,
    closeOthers, closeLeft, closeRight, closeAll,
    setActive
  }
})
