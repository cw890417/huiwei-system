<!-- DictView.vue - 码值管理页面 -->
<template>
  <div class="page-content page-split">
    <div class="card">
      <div class="card-header">
        <div class="filters">
          <el-input v-model="filterType" placeholder="筛选类型" clearable style="width: 200px" />
          <el-button type="primary" @click="loadData">查询</el-button>
        </div>
        <div class="actions">
          <el-upload :before-upload="handleImport" :show-file-list="false" accept=".xlsx">
            <el-button>导入Excel</el-button>
          </el-upload>
          <el-button @click="handleExport">导出Excel</el-button>
          <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
            批量删除{{ selectedIds.length > 0 ? ` (${selectedIds.length})` : '' }}
          </el-button>
          <el-button type="primary" @click="openDialog()">添加码值</el-button>
        </div>
      </div>
    </div>

    <div class="card card--table">
      <el-table :data="paginatedList" v-loading="loading" @selection-change="onSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" min-width="70" align="center" />
        <el-table-column prop="dictType" label="字典类型" min-width="150" show-overflow-tooltip />
        <el-table-column prop="dictLabel" label="标签名" min-width="150" show-overflow-tooltip />
        <el-table-column prop="dictValue" label="字典值" min-width="150" show-overflow-tooltip />
        <el-table-column prop="sortOrder" label="排序" min-width="80" align="center" />
        <el-table-column prop="status" label="状态" min-width="80" align="center">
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
      </el-table>

      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        layout="total, sizes, prev, pager, next"
        :page-sizes="[10, 20, 50]"
      />
    </div>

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
import type { SysDict } from '@/types/dict'

// ========== 数据 ==========
const list = ref<SysDict[]>([])
const loading = ref(false)
const filterType = ref('')
const selectedIds = ref<number[]>([])
const dialogVisible = ref(false)

/** 当前页码 */
const page = ref(1)

/** 每页条数 */
const size = ref(20)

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
