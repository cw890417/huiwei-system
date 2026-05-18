<!-- DictView.vue - 码值管理页面 -->
<template>
  <div class="page-content page-split">
    <!-- 可折叠搜索卡片 -->
    <SearchCard v-model:collapsed="searchCollapsed" @search="search" @reset="resetSearch">
      <el-input v-model="filterType" placeholder="筛选类型" clearable style="width: 200px" />
    </SearchCard>

    <!-- 统一数据表格 -->
    <DataTable
      title="码值列表"
      :data="paginatedList"
      :loading="loading"
      :total="total"
      v-model:page="page"
      v-model:size="size"
      v-model:column-visible="columnVisible"
      :columns="columnConfig"
      @refresh="loadData"
      @page-change="onPageChange"
      @selection-change="onSelectionChange"
    >
      <template #actions>
        <el-upload :before-upload="handleImport" :show-file-list="false" accept=".xlsx">
          <el-button>导入Excel</el-button>
        </el-upload>
        <el-button @click="handleExport">导出Excel</el-button>
        <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
          批量删除{{ selectedIds.length > 0 ? ` (${selectedIds.length})` : '' }}
        </el-button>
        <el-button type="primary" @click="openDialog()">添加码值</el-button>
      </template>

      <el-table-column type="selection" width="50" />
      <el-table-column v-if="(columnVisible['id'] ?? true)" prop="id" label="ID" min-width="70" align="center" sortable />
      <el-table-column v-if="(columnVisible['dictType'] ?? true)" prop="dictType" label="字典类型" min-width="150" align="center" show-overflow-tooltip sortable />
      <el-table-column v-if="(columnVisible['dictLabel'] ?? true)" prop="dictLabel" label="标签名" min-width="150" align="center" show-overflow-tooltip sortable />
      <el-table-column v-if="(columnVisible['dictValue'] ?? true)" prop="dictValue" label="字典值" min-width="150" align="center" show-overflow-tooltip sortable />
      <el-table-column v-if="(columnVisible['sortOrder'] ?? true)" prop="sortOrder" label="排序" min-width="80" align="center" sortable />
      <el-table-column v-if="(columnVisible['status'] ?? true)" prop="status" label="状态" min-width="80" align="center" sortable>
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" align="center" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </DataTable>

    <!-- 添加/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑码值' : '添加码值'" width="500px" @close="resetForm">
      <el-form :model="form" label-width="100px">
        <el-form-item label="字典类型" required>
          <el-input v-model="form.dictType" placeholder="如 delivery_type" />
        </el-form-item>
        <el-form-item label="标签名" required>
          <el-input v-model="form.dictLabel" placeholder="显示名称，如 城配" />
        </el-form-item>
        <el-form-item label="字典值" required>
          <el-input v-model="form.dictValue" placeholder="存储值，如 城配" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="statusSwitch" active-text="启用" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { dictApi } from '@/api/dict'
import SearchCard from '@/components/common/SearchCard.vue'
import DataTable from '@/components/common/DataTable.vue'
import type { ColumnConfig } from '@/components/common/ColumnSettings.vue'
import type { SysDict } from '@/types/dict'

// ========== 数据 ==========
const list = ref<SysDict[]>([])
const loading = ref(false)
const filterType = ref('')
const selectedIds = ref<number[]>([])
const dialogVisible = ref(false)

/** 搜索卡片折叠状态 */
const searchCollapsed = ref(false)

/** 当前页码 */
const page = ref(1)

/** 每页条数 */
const size = ref(20)

/** 列可见性状态 */
const columnVisible = ref<Record<string, boolean>>({})

/** 列配置：用于列可见性管理 */
const columnConfig: ColumnConfig[] = [
  { key: 'id', label: 'ID', required: true },
  { key: 'dictType', label: '字典类型' },
  { key: 'dictLabel', label: '标签名' },
  { key: 'dictValue', label: '字典值' },
  { key: 'sortOrder', label: '排序' },
  { key: 'status', label: '状态' }
]

/** 前端筛选 */
const filteredList = computed(() => {
  if (!filterType.value) return list.value
  return list.value.filter(d => d.dictType.includes(filterType.value))
})

/** 总条数 */
const total = computed(() => filteredList.value.length)

/** 分页后的数据 */
const paginatedList = computed(() => {
  const start = (page.value - 1) * size.value
  return filteredList.value.slice(start, start + size.value)
})

// ========== 表单 ==========
const defaultForm: SysDict = { dictType: '', dictLabel: '', dictValue: '', sortOrder: 0, status: 1 }
const form = ref<SysDict>({ ...defaultForm })
const statusSwitch = ref(true)

function resetForm() {
  form.value = { ...defaultForm }
  statusSwitch.value = true
}

function openDialog(row?: SysDict) {
  if (row) {
    form.value = { ...row }
    statusSwitch.value = row.status === 1
  } else {
    resetForm()
  }
  dialogVisible.value = true
}

// ========== 选择 ==========
function onSelectionChange(rows: SysDict[]) {
  selectedIds.value = rows.map(r => r.id!).filter(Boolean) as number[]
}

// ========== 数据加载 ==========

/** 搜索：重置页码（客户端筛选自动生效） */
function search() { page.value = 1 }

/** 重置搜索条件 */
function resetSearch() {
  filterType.value = ''
  page.value = 1
}

/** 分页变化：客户端分页，无需额外处理 */
function onPageChange() { /* v-model 自动驱动 computed */ }

async function loadData() {
  loading.value = true
  page.value = 1
  try {
    list.value = await dictApi.listAll() as any
  } finally {
    loading.value = false
  }
}

// ========== CRUD ==========
async function handleSave() {
  if (!form.value.dictType || !form.value.dictLabel || !form.value.dictValue) {
    ElMessage.warning('请填写字典类型、标签名和字典值')
    return
  }
  form.value.status = statusSwitch.value ? 1 : 0
  try {
    if (form.value.id) {
      await dictApi.update(form.value.id, form.value)
      ElMessage.success('更新成功')
    } else {
      await dictApi.create(form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } catch {
    // 错误由拦截器统一提示
  }
}

async function handleDelete(row: SysDict) {
  await ElMessageBox.confirm(`确定删除码值「${row.dictLabel}」吗？`, '确认', { type: 'warning' })
  try {
    await dictApi.delete(row.id!)
    ElMessage.success('已删除')
    loadData()
  } catch { /* 取消或错误 */ }
}

async function handleBatchDelete() {
  await ElMessageBox.confirm(`确定删除选中的 ${selectedIds.value.length} 条码值吗？`, '批量删除', { type: 'warning' })
  try {
    await dictApi.batchDelete(selectedIds.value)
    ElMessage.success('批量删除成功')
    selectedIds.value = []
    loadData()
  } catch { /* 取消或错误 */ }
}

// ========== 导入导出 ==========
async function handleImport(file: File) {
  try {
    const res = await dictApi.importExcel(file) as any
    ElMessage.success(typeof res === 'string' ? res : '导入成功')
    loadData()
  } catch { /* 错误已由拦截器提示 */ }
  return false
}

async function handleExport() {
  try {
    await dictApi.exportExcel()
    ElMessage.success('导出成功')
  } catch { ElMessage.error('导出失败') }
}

onMounted(() => loadData())
</script>
