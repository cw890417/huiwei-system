<!--
  LeaderView.vue - 团长管理页面组件
  功能：团长的增删改查（CRUD）、Excel 批量导入导出、按姓名和配送方式筛选、分页展示
  数据通过 Pinia store (useLeaderStore) 管理，与后端 REST API 交互
-->
<template>
  <div class="page-content page-split">
    <!-- 可折叠搜索卡片 -->
    <SearchCard v-model:collapsed="searchCollapsed" @search="search" @reset="resetSearch">
      <el-input v-model="keyword" placeholder="搜索团长名" clearable style="width: 200px" @keyup.enter="search" />
      <el-select v-model="deliveryType" placeholder="配送方式" clearable style="width: 140px">
        <el-option v-for="d in deliveryTypeOptions" :key="d.dictValue" :label="d.dictLabel" :value="d.dictValue" />
      </el-select>
    </SearchCard>

    <!-- 统一数据表格 -->
    <DataTable
      title="团长列表"
      :data="store.leaders"
      :loading="store.loading"
      :total="store.total"
      v-model:page="page"
      v-model:size="size"
      v-model:column-visible="columnVisible"
      :columns="columnConfig"
      @refresh="fetchData"
      @page-change="fetchData"
      @selection-change="handleSelectionChange"
    >
      <template #actions>
        <el-upload :before-upload="handleImport" :show-file-list="false" accept=".xlsx">
          <el-button>导入Excel</el-button>
        </el-upload>
        <el-button @click="handleExport">导出excel</el-button>
        <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
          批量删除{{ selectedIds.length > 0 ? ` (${selectedIds.length})` : '' }}
        </el-button>
        <el-button type="primary" @click="openDialog()">添加团长</el-button>
      </template>

      <el-table-column type="selection" width="50" />
      <el-table-column v-if="(columnVisible['name'] ?? true)" prop="name" label="团长姓名" min-width="100" align="center" show-overflow-tooltip sortable />
      <el-table-column v-if="(columnVisible['wxName'] ?? true)" prop="wxName" label="微信名" min-width="100" align="center" show-overflow-tooltip sortable />
      <el-table-column v-if="(columnVisible['phone'] ?? true)" prop="phone" label="电话" min-width="110" align="center" show-overflow-tooltip sortable />
      <el-table-column v-if="(columnVisible['deliveryType'] ?? true)" prop="deliveryType" label="配送方式" min-width="90" align="center" sortable>
        <template #default="{ row }">
          <el-tag :type="deliveryTagType(row.deliveryType)">{{ row.deliveryType }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column v-if="(columnVisible['address'] ?? true)" prop="address" label="地址" min-width="200" align="center" show-overflow-tooltip sortable />
      <el-table-column v-if="(columnVisible['deliveryFee'] ?? true)" prop="deliveryFee" label="配送费" min-width="100" align="right" class-name="col-money" :formatter="formatMoney" sortable />
      <el-table-column label="操作" width="180" align="center">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </DataTable>

    <!-- 添加/编辑团长弹窗：根据 form.id 是否存在判断是新增还是编辑模式 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑团长' : '添加团长'" width="600px" @close="resetForm">
      <!-- 团长信息表单 -->
      <el-form :model="form" label-width="100px">
        <el-form-item label="团长姓名" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="微信名">
          <el-input v-model="form.wxName" />
        </el-form-item>
        <el-form-item label="微信号">
          <el-input v-model="form.wxId" />
        </el-form-item>
        <el-form-item label="联系电话" required>
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="配送方式" required>
          <el-select v-model="form.deliveryType" style="width: 100%">
            <el-option v-for="d in deliveryTypeOptions" :key="d.dictValue" :label="d.dictLabel" :value="d.dictValue" />
          </el-select>
        </el-form-item>
        <el-form-item label="配送费">
          <!-- 数字输入：最小为0，保留两位小数 -->
          <el-input-number v-model="form.deliveryFee" :min="0" :precision="2" />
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
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useLeaderStore } from '@/stores/leader'
import { dictApi } from '@/api/dict'
import { formatMoney } from '@/utils/format'
import SearchCard from '@/components/common/SearchCard.vue'
import DataTable from '@/components/common/DataTable.vue'
import type { ColumnConfig } from '@/components/common/ColumnSettings.vue'
import type { Leader } from '@/types/leader'
import type { SysDict } from '@/types/dict'

// ========== 状态管理 ==========

/** 使用 Pinia 团长 Store，管理列表数据、加载状态、CRUD 操作 */
const store = useLeaderStore()

/**
 * 搜索关键词：按团长姓名模糊搜索
 * 绑定到搜索输入框，实现双向绑定
 */
const keyword = ref('')

/**
 * 配送方式筛选值：从码值表动态加载
 * 绑定到下拉选择框，切换时重置页码并重新请求
 */
const deliveryType = ref('')

/** 配送方式可选列表（从 sys_dict 表加载，类型为 delivery_type） */
const deliveryTypeOptions = ref<SysDict[]>([])

/** 当前页码 */
const page = ref(1)

/** 每页条数，默认20条 */
const size = ref(20)

/** 批量删除已选中的团长 ID 列表 */
const selectedIds = ref<number[]>([])

/** 添加/编辑弹窗的显示状态 */
const dialogVisible = ref(false)

/** 搜索卡片折叠状态 */
const searchCollapsed = ref(false)

// ========== 表单相关 ==========

/**
 * 团长表单的默认空值
 * 用于重置表单和新增团长时初始化
 */
const defaultForm: Leader = {
  name: '', wxName: '', wxId: '', phone: '', address: '',
  province: '', city: '', district: '', deliveryType: '', lng: 0, lat: 0, deliveryFee: 0
}

/** 当前编辑的表单数据 */
const form = ref<Leader>({ ...defaultForm })

/**
 * 重置表单为默认空值
 * 在弹窗关闭和新增团长时调用
 */
function resetForm() {
  form.value = { ...defaultForm }
}

/** 列可见性状态 */
const columnVisible = ref<Record<string, boolean>>({})

/** 列配置：用于列可见性管理 */
const columnConfig: ColumnConfig[] = [
  { key: 'name', label: '团长姓名', required: true },
  { key: 'wxName', label: '微信名' },
  { key: 'phone', label: '电话' },
  { key: 'deliveryType', label: '配送方式' },
  { key: 'address', label: '地址' },
  { key: 'deliveryFee', label: '配送费' }
]

// ========== 工具函数 ==========

/**
 * 根据配送方式返回对应的 Element Plus 标签类型（颜色）
 * @param type - 配送方式字符串（城配/自提/送市场/暂放）
 * @returns ElTag 的 type 属性值（success/warning/info/''）
 *
 * 颜色映射：
 * - 城配（城市配送）→ 绿色（success）
 * - 自提 → 橙色（warning）
 * - 送市场 → 默认色
 * - 暂放 → 灰色（info）
 */
function deliveryTagType(type: string) {
  const map: Record<string, string> = { '城配': 'success', '自提': 'warning', '送市场': '', '暂放': 'info' }
  return map[type] || ''
}

// ========== 数据获取 ==========

/**
 * 从 Store 获取团长列表数据
 * 将当前页码、每页条数、搜索关键词、配送方式作为参数传给 Store
 * Store 内部会调用后端 API 进行分页查询，结果写入 store.leaders 和 store.total
 */
function fetchData() {
  store.fetchLeaders({ page: page.value, size: size.value, keyword: keyword.value, deliveryType: deliveryType.value })
}

/**
 * 搜索处理函数
 * 将页码重置为第1页后重新获取数据
 * 确保筛选条件变更后从第一页开始展示
 */
function search() { page.value = 1; fetchData() }

/** 重置搜索条件 */
function resetSearch() {
  keyword.value = ''
  deliveryType.value = ''
  page.value = 1
  fetchData()
}

// ========== 弹窗操作 ==========

/**
 * 打开添加/编辑弹窗
 * @param leader - 可选的团长数据，传入时进入编辑模式，不传时进入新增模式
 *
 * 逻辑：
 * - 传入了 leader → 复制该团长的数据到表单（编辑模式）
 * - 未传入 → 使用默认空表单（新增模式）
 */
function openDialog(leader?: Leader) {
  form.value = leader ? { ...leader } : { ...defaultForm }
  dialogVisible.value = true
}

// ========== CRUD 操作 ==========

/**
 * 保存团长信息（新增或更新）
 *
 * 业务流程：
 * 1. 调用 Store 的 save 方法，Store 内部根据 form.id 是否存在判断是新增（POST）还是更新（PUT）
 * 2. 保存成功后提示成功、关闭弹窗、刷新列表
 * 3. 保存失败时显示错误提示
 */
async function handleSave() {
  if (!form.value.name.trim()) return ElMessage.warning('团长姓名不能为空')
  if (!form.value.phone.trim()) return ElMessage.warning('联系电话不能为空')
  if (!form.value.deliveryType) return ElMessage.warning('请选择配送方式')
  try {
    await store.save(form.value)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchData()
  } catch { /* 错误已由 axios 拦截器统一提示 */ }
}

/**
 * 删除团长
 * @param row - 要删除的团长数据行
 *
 * 业务流程：
 * 1. 弹出确认对话框（带警告样式），要求用户二次确认
 * 2. 确认后调用 Store 的 remove 方法执行删除（DELETE 请求）
 * 3. 删除成功后提示并刷新列表
 *
 * 注意：ElMessageBox.confirm 用户取消时会抛出异常，该异常不在 catch 中处理
 * 按 Element Plus 规范，取消操作直接静默忽略
 */
async function handleDelete(row: Leader) {
  await ElMessageBox.confirm('确定删除该团长？', '确认', { type: 'warning' })
  try {
    await store.remove(row.id!)
    ElMessage.success('已删除')
    fetchData()
  } catch { ElMessage.error('删除失败') }
}

// ========== 批量删除 ==========

/**
 * 表格多选变化处理：记录当前选中行的 ID 列表
 * @param selection - Element Plus 表格选中的行数据数组
 */
function handleSelectionChange(selection: Leader[]) {
  selectedIds.value = selection.map(r => r.id!)
}

/**
 * 批量删除团长
 *
 * 业务流程：
 * 1. 弹出确认对话框，显示要删除的数量
 * 2. 确认后调用 Store 的 removeBatch 方法
 * 3. 删除成功后清空选中、提示、刷新列表
 */
async function handleBatchDelete() {
  await ElMessageBox.confirm(`确定删除选中的 ${selectedIds.value.length} 位团长？`, '批量删除', { type: 'warning' })
  try {
    await store.removeBatch(selectedIds.value)
    ElMessage.success(`已删除 ${selectedIds.value.length} 位团长`)
    selectedIds.value = []
    fetchData()
  } catch { ElMessage.error('批量删除失败') }
}

// ========== 导入导出 ==========

/**
 * 导出团长数据到 Excel
 *
 * 业务流程：
 * 1. 调用 Store 的 exportLeaders 方法，传入当前筛选条件（关键词+配送方式）
 * 2. 后端生成 Excel 文件并触发浏览器下载
 * 3. 导出成功/失败时显示相应提示
 *
 * 注意：导出会应用于当前筛选条件，实现"所见即所得"的导出
 */
async function handleExport() {
  try {
    await store.exportLeaders(keyword.value, deliveryType.value)
    ElMessage.success('导出成功')
  } catch { ElMessage.error('导出失败') }
}

/**
 * Excel 导入团长数据
 * @param file - 用户选择的 Excel 文件对象
 * @returns false 阻止 el-upload 的默认上传行为（由 Store 自行处理 HTTP 请求）
 *
 * 业务流程：
 * 1. el-upload 选中文件后，before-upload 钩子触发此函数
 * 2. 将 File 对象传给 Store 的 importLeaders 方法
 * 3. Store 内部使用 FormData 将文件上传到后端解析
 * 4. 导入成功后显示导入条数并刷新列表
 * 5. 返回 false 阻止 el-upload 默认的 action 上传
 */
async function handleImport(file: File) {
  try {
    // Store 返回导入成功的记录数
    const count = await store.importLeaders(file) as any
    ElMessage.success(`成功导入 ${count} 条记录`)
    fetchData()
  } catch { /* 错误已由 axios 拦截器统一提示 */ }
  return false
}

// 组件挂载时加载配送方式码值和团长列表
onMounted(async () => {
  try {
    deliveryTypeOptions.value = await dictApi.listByType('delivery_type') as any
  } catch { /* 加载失败则使用空列表，下拉框无选项 */ }
  fetchData()
})
</script>
