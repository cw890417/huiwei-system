<!--
  AppTabBar.vue - 多标签页栏组件

  渲染已打开的标签页，支持：
  - 水平滚动（溢出时左右箭头按钮 + 鼠标滚轮）
  - 右键上下文菜单（关闭/固定/关闭其它/关闭左侧/关闭右侧/关闭全部）
  - 首页标签不可关闭，固定标签不可关闭
  - 点击标签切换路由
-->
<template>
  <div class="tab-bar" v-if="tabStore.tabs.length > 0">
    <!-- 左滚动箭头 -->
    <button
      v-show="canScrollLeft"
      class="tab-bar__arrow"
      @click="scrollLeft"
    >
      <el-icon :size="14"><ArrowLeft /></el-icon>
    </button>

    <!-- 标签列表容器 -->
    <div
      ref="scrollContainer"
      class="tab-bar__list"
      @wheel.prevent="onWheel"
    >
      <div
        v-for="tab in tabStore.tabs"
        :key="tab.path"
        :ref="el => setTabRef(tab.path, el)"
        :class="[
          'tab-bar__tab',
          { 'tab-bar__tab--active': tabStore.activeTab === tab.path }
        ]"
        @click="switchTab(tab.path)"
        @contextmenu.prevent="onContextMenu($event, tab)"
      >
        <!-- 首页图标 -->
        <el-icon v-if="tabStore.isHome(tab.path)" :size="15"><HomeFilled /></el-icon>
        <!-- 菜单图标（非首页） -->
        <el-icon v-else-if="tab.icon" :size="15"><component :is="tab.icon" /></el-icon>
        <!-- 固定图标 -->
        <el-icon v-if="!tabStore.isHome(tab.path) && tabStore.isPinned(tab.path)" :size="11" class="tab-bar__pin-icon"><StarFilled /></el-icon>
        <!-- 标签标题 -->
        <span class="tab-bar__title">{{ tab.title }}</span>
        <!-- 关闭按钮（首页和固定标签不显示） -->
        <button
          v-if="tabStore.isClosable(tab.path)"
          class="tab-bar__close"
          @click.stop="tabStore.closeTab(tab.path)"
        >
          <el-icon :size="12"><Close /></el-icon>
        </button>
      </div>
    </div>

    <!-- 右滚动箭头 -->
    <button
      v-show="canScrollRight"
      class="tab-bar__arrow"
      @click="scrollRight"
    >
      <el-icon :size="14"><ArrowRight /></el-icon>
    </button>

    <!-- 右键菜单 -->
    <div
      v-if="contextMenu.visible"
      class="tab-bar__context-menu"
      :style="{ left: contextMenu.x + 'px', top: contextMenu.y + 'px' }"
    >
      <div
        class="tab-bar__context-item"
        v-if="tabStore.isClosable(contextMenu.path)"
        @click="handleMenu('close')"
      >关闭</div>
      <div
        class="tab-bar__context-item"
        v-if="!tabStore.isHome(contextMenu.path) && !tabStore.isPinned(contextMenu.path)"
        @click="handleMenu('pin')"
      >固定标签</div>
      <div
        class="tab-bar__context-item"
        v-if="tabStore.isPinned(contextMenu.path)"
        @click="handleMenu('unpin')"
      >取消固定</div>
      <div class="tab-bar__context-item" @click="handleMenu('closeOthers')">关闭其它</div>
      <div class="tab-bar__context-item" @click="handleMenu('closeLeft')">关闭左侧</div>
      <div class="tab-bar__context-item" @click="handleMenu('closeRight')">关闭右侧</div>
      <div class="tab-bar__context-divider"></div>
      <div class="tab-bar__context-item" @click="handleMenu('closeAll')">关闭全部</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useTabStore } from '@/stores/tabs'
import { useMenuStore } from '@/stores/menu'
import { findBreadcrumb, findMenuIcon } from '@/utils/menu'

const route = useRoute()
const router = useRouter()
const tabStore = useTabStore()
const menuStore = useMenuStore()

// ===== 滚动 =====

const scrollContainer = ref<HTMLElement | null>(null)
const canScrollLeft = ref(false)
const canScrollRight = ref(false)

function updateScrollState() {
  const el = scrollContainer.value
  if (!el) return
  canScrollLeft.value = el.scrollLeft > 0
  canScrollRight.value = el.scrollLeft + el.clientWidth < el.scrollWidth - 1
}

function scrollLeft() {
  scrollContainer.value?.scrollBy({ left: -200, behavior: 'smooth' })
}

function scrollRight() {
  scrollContainer.value?.scrollBy({ left: 200, behavior: 'smooth' })
}

function onWheel(e: WheelEvent) {
  scrollContainer.value?.scrollBy({ left: e.deltaY, behavior: 'auto' })
}

// ===== 右键菜单 =====

const contextMenu = ref<{
  visible: boolean
  x: number
  y: number
  path: string
}>({ visible: false, x: 0, y: 0, path: '' })

function onContextMenu(e: MouseEvent, tab: { path: string }) {
  // 首页不显示右键菜单
  if (tabStore.isHome(tab.path)) return

  const rect = (e.currentTarget as HTMLElement).closest('.tab-bar')?.getBoundingClientRect()
  contextMenu.value = {
    visible: true,
    x: e.clientX - (rect?.left ?? 0),
    y: e.clientY - (rect?.top ?? 0),
    path: tab.path
  }
  document.addEventListener('click', closeContextMenu, { once: true })
}

function closeContextMenu() {
  contextMenu.value.visible = false
}

function handleMenu(action: string) {
  const path = contextMenu.value.path
  switch (action) {
    case 'close': tabStore.closeTab(path); break
    case 'pin': tabStore.pinTab(path); break
    case 'unpin': tabStore.unpinTab(path); break
    case 'closeOthers': tabStore.closeOthers(path); break
    case 'closeLeft': tabStore.closeLeft(path); break
    case 'closeRight': tabStore.closeRight(path); break
    case 'closeAll': tabStore.closeAll(); break
  }
  closeContextMenu()
}

// ===== 标签切换 =====

function switchTab(path: string) {
  tabStore.setActive(path)
  router.push(path)
}

/** 从菜单树获取面包屑链，拼接为标签标题，同时返回图标 */
function getTabInfo(path: string): { title: string; icon?: string } {
  const crumbs = findBreadcrumb(menuStore.menuTree, path)
  const title = crumbs.length > 0 ? crumbs[crumbs.length - 1].name : path
  const icon = findMenuIcon(menuStore.menuTree, path)
  return { title, icon }
}

// ===== 路由变化自动打开标签 =====

watch(
  () => route.path,
  (path) => {
    if (path && path !== '/') {
      const { title, icon } = getTabInfo(path)
      tabStore.openTab(path, title, icon)
    }
    nextTick(updateScrollState)
  },
  { immediate: true }
)

// ===== 标签 ref 管理（用于滚动到激活标签） =====

const tabRefs: Record<string, HTMLElement | null> = {}

function setTabRef(path: string, el: any) {
  if (el) {
    tabRefs[path] = el as HTMLElement
  }
}

// 激活标签切换时滚动到可见
watch(() => tabStore.activeTab, (path) => {
  nextTick(() => {
    const el = tabRefs[path]
    if (el) {
      el.scrollIntoView({ behavior: 'smooth', block: 'nearest', inline: 'nearest' })
    }
  })
})
</script>

<style scoped>
.tab-bar {
  height: 40px;
  background: #fafbfc;
  border-bottom: 1px solid #e8eaed;
  display: flex;
  align-items: center;
  flex-shrink: 0;
  position: relative;
  padding: 0 4px;
}

.tab-bar__arrow {
  width: 30px;
  height: 30px;
  border-radius: 4px;
  border: 1px solid #e8eaed;
  background: #fff;
  color: #9ca3af;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  margin: 0 2px;
}

.tab-bar__arrow:hover {
  color: #646cff;
  border-color: #c7c7ff;
}

.tab-bar__list {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 2px;
  overflow-x: auto;
  overflow-y: hidden;
  scrollbar-width: none;
  height: 100%;
}

.tab-bar__list::-webkit-scrollbar {
  display: none;
}

.tab-bar__tab {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 5px 10px 5px 12px;
  border-radius: 4px;
  font-size: 13px;
  color: #6b7280;
  cursor: pointer;
  white-space: nowrap;
  user-select: none;
  border: 1px solid transparent;
  transition: all 0.15s;
  height: 32px;
  flex-shrink: 0;
  max-width: 180px;
}

.tab-bar__tab:hover {
  background: #f3f4f6;
  color: #374151;
}

.tab-bar__tab--active {
  background: #f0f0ff;
  color: #646cff;
  border-color: #c7c7ff;
  font-weight: 500;
}

.tab-bar__pin-icon {
  color: #f59e0b;
}

.tab-bar__title {
  overflow: hidden;
  text-overflow: ellipsis;
}

.tab-bar__close {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 18px;
  height: 18px;
  border-radius: 3px;
  border: none;
  background: transparent;
  color: #9ca3af;
  cursor: pointer;
  padding: 0;
  flex-shrink: 0;
  opacity: 0;
  transition: all 0.15s;
}

.tab-bar__tab:hover .tab-bar__close {
  opacity: 1;
}

.tab-bar__close:hover {
  background: #e5e7eb;
  color: #ef4444;
}

/* ===== 右键菜单 ===== */
.tab-bar__context-menu {
  position: absolute;
  z-index: 1000;
  background: #fff;
  border: 1px solid #e8eaed;
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  padding: 4px 0;
  min-width: 120px;
}

.tab-bar__context-item {
  padding: 6px 16px;
  font-size: 13px;
  color: #374151;
  cursor: pointer;
  transition: background 0.1s;
}

.tab-bar__context-item:hover {
  background: #f0f0ff;
  color: #646cff;
}

.tab-bar__context-divider {
  height: 1px;
  background: #e8eaed;
  margin: 4px 0;
}
</style>
