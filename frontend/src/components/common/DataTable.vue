<!--
  DataTable.vue - 统一数据表格组件

  封装表格外壳：Card + TableToolbar + .table-area + el-table + el-pagination
  .table-area 承接 flex 高度并 overflow-y:auto 滚动，
  表头通过 position:sticky 固定在顶部，数据行自然滚动。

  使用方式：
  <DataTable title="列表" :data="list" :loading="loading" :total="total"
    v-model:page="page" v-model:size="size"
    :columns="columnConfig" v-model:column-visible="colVisible"
    @refresh="fetchData" @page-change="fetchData"
    @selection-change="onSelect" @sort-change="onSort">
    <template #actions>...</template>
    <el-table-column ... />
  </DataTable>
-->
<template>
  <div class="card card--table">
    <TableToolbar :title="title" @refresh="$emit('refresh')">
      <template #actions>
        <slot name="actions" />
      </template>
      <template #settings>
        <slot name="settings">
          <ColumnSettings v-if="columns.length > 0" :columns="columns" @change="onColChange" />
        </slot>
      </template>
    </TableToolbar>

    <div class="table-area">
      <el-table
        :data="data"
        v-loading="loading"
        @selection-change="onSelectionChange"
        @sort-change="onSortChange"
      >
        <slot />
      </el-table>
    </div>

    <el-pagination
      v-if="total > 0"
      v-model:current-page="page"
      v-model:page-size="size"
      :total="total"
      :page-sizes="pageSizes"
      layout="total, sizes, prev, pager, next"
      @change="onPageChange"
    />
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import TableToolbar from '@/components/common/TableToolbar.vue'
import ColumnSettings, { type ColumnConfig } from '@/components/common/ColumnSettings.vue'

const props = withDefaults(defineProps<{
  title?: string
  data?: any[]
  loading?: boolean
  total?: number
  pageSizes?: number[]
  columns?: ColumnConfig[]
  columnVisible?: Record<string, boolean>
}>(), {
  data: () => [],
  loading: false,
  total: 0,
  pageSizes: () => [10, 20, 50],
  columns: () => [],
  columnVisible: () => ({})
})

const page = defineModel<number>('page', { default: 1 })
const size = defineModel<number>('size', { default: 20 })
const columnVisible = defineModel<Record<string, boolean>>('columnVisible', { default: () => ({}) })

const emit = defineEmits<{
  'refresh': []
  'page-change': []
  'selection-change': [selection: any[]]
  'sort-change': [sort: { prop: string; order: string | null }]
  'column-visibility-change': [key: string, visible: boolean]
}>()

function onPageChange() {
  emit('page-change')
}

function onSelectionChange(selection: any[]) {
  emit('selection-change', selection)
}

function onSortChange(sort: { prop: string; order: string | null }) {
  emit('sort-change', sort)
}

function onColChange(key: string, visible: boolean) {
  columnVisible.value[key] = visible
  emit('column-visibility-change', key, visible)
}
</script>

<style scoped>
/* 防止外层 card--table 和内部 table-area 双重滚动导致列错位 */
.card--table {
  overflow: hidden;
}

/* 表格区域：flex 占满剩余高度，统一接管滚动 */
.table-area {
  flex: 1;
  min-height: 0;
  overflow: auto;
}

/* 取消 el-table 自带的 overflow:hidden 以放开 sticky 表头 */
.table-area :deep(.el-table) {
  overflow: visible !important;
}

  /* 表头吸附在滚动容器顶部 */
  .table-area :deep(.el-table__header-wrapper) {
    position: sticky;
    top: 0;
    z-index: 10;
  }
</style>
