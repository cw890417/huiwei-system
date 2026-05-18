<!--
  ProductView.vue - 商品管理页面组件
  功能：商品的增删改查（CRUD）、Excel 批量导入、按名称和分类筛选、分页展示
  分类数据从码值表（sys_dict，类型 product_category）动态加载
  数据通过 Pinia store (useProductStore) 管理，与后端 REST API 交互
-->
<template>
  <div class="page-content page-split">
    <!-- 可折叠搜索卡片 -->
    <SearchCard v-model:collapsed="searchCollapsed" @search="search" @reset="resetSearch">
      <el-input v-model="keyword" placeholder="搜索商品名" clearable style="width: 200px" @keyup.enter="search" />
      <el-select v-model="categoryId" placeholder="分类" clearable style="width: 150px">
        <el-option v-for="c in categoryOptions" :key="c.dictValue" :label="c.dictLabel" :value="Number(c.dictValue)" />
      </el-select>
    </SearchCard>

    <!-- 统一数据表格 -->
    <DataTable
      title="商品列表"
      :data="store.products"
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
        <el-button @click="handleExport">导出Excel</el-button>
        <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
          批量删除{{ selectedIds.length > 0 ? ` (${selectedIds.length})` : '' }}
        </el-button>
        <el-button type="primary" @click="openDialog()">添加商品</el-button>
      </template>

      <el-table-column type="selection" width="50" />
      <el-table-column v-if="(columnVisible['code'] ?? true)" prop="code" label="编号" min-width="90" align="center" show-overflow-tooltip sortable />
      <el-table-column v-if="(columnVisible['name'] ?? true)" prop="name" label="商品名称" min-width="120" align="center" show-overflow-tooltip sortable />
      <el-table-column v-if="(columnVisible['spec'] ?? true)" prop="spec" label="规格" min-width="100" align="center" show-overflow-tooltip sortable />
      <el-table-column v-if="(columnVisible['unit'] ?? true)" prop="unit" label="单位" min-width="70" align="center" show-overflow-tooltip sortable />
      <el-table-column v-if="(columnVisible['price'] ?? true)" prop="price" label="售价" min-width="100" align="right" class-name="col-money" :formatter="formatMoney" sortable />
      <el-table-column v-if="(columnVisible['categoryName'] ?? true)" prop="categoryName" label="分类" min-width="90" align="center" show-overflow-tooltip sortable />
      <el-table-column label="操作" width="180" align="center" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </DataTable>

    <!-- ===== 商品添加/编辑弹窗 ===== -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑商品' : '添加商品'" width="600px" @close="resetForm">
      <!-- 商品信息表单：7个字段 -->
      <el-form :model="form" label-width="100px">
        <el-form-item label="商品名称" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="编号" required>
          <el-input v-model="form.code" />
        </el-form-item>
        <el-form-item label="规格">
          <el-input v-model="form.spec" />
        </el-form-item>
        <el-form-item label="单位">
          <el-input v-model="form.unit" />
        </el-form-item>
        <!-- 分类选择：下拉选项从码值表（product_category）动态加载 -->
        <el-form-item label="分类" required>
          <el-select v-model="form.categoryId" clearable style="width: 100%">
            <el-option v-for="c in categoryOptions" :key="c.dictValue" :label="c.dictLabel" :value="Number(c.dictValue)" />
          </el-select>
        </el-form-item>
        <!-- 售价：数字输入，最小0，保留两位小数 -->
        <el-form-item label="售价">
          <el-input-number v-model="form.price" :min="0" :precision="2" />
        </el-form-item>
        <!-- 成本价：用于核算利润 -->
        <el-form-item label="成本价">
          <el-input-number v-model="form.costPrice" :min="0" :precision="2" />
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
import { useProductStore } from '@/stores/product'
import { dictApi } from '@/api/dict'
import { formatMoney } from '@/utils/format'
import SearchCard from '@/components/common/SearchCard.vue'
import DataTable from '@/components/common/DataTable.vue'
import type { ColumnConfig } from '@/components/common/ColumnSettings.vue'
import type { Product } from '@/types/product'
import type { SysDict } from '@/types/dict'

// ========== 状态管理 ==========

/** 使用 Pinia 商品 Store，管理商品列表、分类列表、加载状态、CRUD 操作 */
const store = useProductStore()

/**
 * 搜索关键词：按商品名称模糊搜索
 * 绑定到搜索输入框，实现双向绑定
 */
const keyword = ref('')

/**
 * 分类筛选值：按商品分类ID精确筛选
 * 绑定到下拉选择框，切换时重置页码并重新请求
 */
const categoryId = ref<number | undefined>()

/** 当前页码 */
const page = ref(1)

/** 每页条数，默认20条 */
const size = ref(20)

/** 批量删除已选中的商品 ID 列表 */
const selectedIds = ref<number[]>([])

/** 商品添加/编辑弹窗的显示状态 */
const dialogVisible = ref(false)

/** 搜索卡片折叠状态 */
const searchCollapsed = ref(false)

/** 分类选项（从 sys_dict 表加载，类型为 product_category） */
const categoryOptions = ref<SysDict[]>([])

// ========== 表单相关 ==========

/**
 * 商品表单的默认空值
 * 包含所有商品实体字段的初始值
 * convertFactor（换算系数）和 volumeFactor（体积系数）默认为1
 * status 默认为1（启用状态）
 */
const defaultForm: Product = {
  name: '', code: '', spec: '', categoryId: null, unit: '',
  convertFactor: 1, volumeFactor: 1, costPrice: 0, price: 0, status: 1
}

/** 当前编辑的表单数据 */
const form = ref<Product>({ ...defaultForm })

/**
 * 重置表单为默认空值
 * 在弹窗关闭和新增商品时调用
 */
function resetForm() { form.value = { ...defaultForm } }

/** 列可见性状态 */
const columnVisible = ref<Record<string, boolean>>({})

/** 列配置：用于列可见性管理 */
const columnConfig: ColumnConfig[] = [
  { key: 'code', label: '编号', required: true },
  { key: 'name', label: '商品名称', required: true },
  { key: 'spec', label: '规格' },
  { key: 'unit', label: '单位' },
  { key: 'price', label: '售价' },
  { key: 'categoryName', label: '分类' }
]

// ========== 数据获取 ==========

/**
 * 从 Store 获取商品列表数据
 * 将当前页码、每页条数、搜索关键词、分类ID作为参数传给 Store
 * Store 内部会调用后端 API 进行分页查询
 */
function fetchData() {
  store.fetchProducts({ page: page.value, size: size.value, keyword: keyword.value, categoryId: categoryId.value })
}

/**
 * 搜索处理函数
 * 将页码重置为第1页后重新获取数据
 */
function search() { page.value = 1; fetchData() }

/** 重置搜索条件 */
function resetSearch() {
  keyword.value = ''
  categoryId.value = undefined
  page.value = 1
  fetchData()
}

// ========== 商品弹窗操作 ==========

/**
 * 打开商品添加/编辑弹窗
 * @param product - 可选的商品数据，传入时进入编辑模式，不传时进入新增模式
 *
 * 逻辑：
 * - 传入了 product → 复制该商品数据到表单（编辑模式）
 * - 未传入 → 使用默认空表单（新增模式）
 */
function openDialog(product?: Product) {
  form.value = product ? { ...product } : { ...defaultForm }
  dialogVisible.value = true
}

// ========== 商品 CRUD 操作 ==========

/**
 * 保存商品信息（新增或更新）
 *
 * 业务流程：
 * 1. 调用 Store 的 save 方法，Store 内部根据 form.id 是否存在判断是 POST（新增）还是 PUT（更新）
 * 2. 保存成功后提示、关闭弹窗、刷新列表
 * 3. 保存失败时显示错误提示
 */
async function handleSave() {
  // 必填校验：编号、商品名称、分类不能为空
  if (!form.value.name.trim()) return ElMessage.warning('商品名称不能为空')
  if (!form.value.code.trim()) return ElMessage.warning('编号不能为空')
  if (form.value.categoryId == null) return ElMessage.warning('请选择分类')
  try {
    await store.save(form.value)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchData()
  } catch { /* 错误已由 axios 拦截器统一提示 */ }
}

/**
 * 删除商品
 * @param row - 要删除的商品数据行
 *
 * 业务流程：
 * 1. 弹出确认对话框，要求用户二次确认
 * 2. 确认后调用 Store 的 remove 方法（DELETE 请求）
 * 3. 删除成功后提示并刷新列表
 */
async function handleDelete(row: Product) {
  await ElMessageBox.confirm('确定删除该商品？', '确认', { type: 'warning' })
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
function handleSelectionChange(selection: Product[]) {
  selectedIds.value = selection.map(r => r.id!)
}

/**
 * 批量删除商品
 *
 * 业务流程：
 * 1. 弹出确认对话框，显示要删除的数量
 * 2. 确认后调用 Store 的 removeBatch 方法
 * 3. 删除成功后清空选中、提示、刷新列表
 */
async function handleBatchDelete() {
  await ElMessageBox.confirm(`确定删除选中的 ${selectedIds.value.length} 件商品？`, '批量删除', { type: 'warning' })
  try {
    await store.removeBatch(selectedIds.value)
    ElMessage.success(`已删除 ${selectedIds.value.length} 件商品`)
    selectedIds.value = []
    fetchData()
  } catch { ElMessage.error('批量删除失败') }
}

// ========== Excel 导入 ==========

/**
 * Excel 导入商品数据
 * @param file - 用户选择的 Excel 文件对象
 * @returns false 阻止 el-upload 的默认上传行为
 *
 * 业务流程：
 * 1. el-upload 的 before-upload 钩子触发此函数
 * 2. 将 File 对象传给 Store 的 importProducts 方法
 * 3. Store 内部使用 FormData 将文件上传到后端，后端解析 Excel 并批量写入数据库
 * 4. 导入成功后显示条数并刷新列表
 * 5. 返回 false 阻止 el-upload 默认上传行为（避免走默认 action）
 *
 * 注意：与 LeaderView 的导入逻辑完全一致，只是调用不同的 Store 方法
 */
async function handleImport(file: File) {
  try {
    const count = await store.importProducts(file) as any
    ElMessage.success(`成功导入 ${count} 条记录`)
    fetchData()
  } catch { /* 错误已由 axios 拦截器统一提示 */ }
  return false
}

// ========== Excel 导出 ==========

/**
 * 导出商品数据到 Excel
 *
 * 业务流程：
 * 1. 调用 Store 的 exportProducts 方法，传入当前筛选条件（关键词+分类）
 * 2. 后端生成 Excel 文件并触发浏览器下载
 * 3. 导出成功/失败时显示相应提示
 *
 * 注意：导出会应用当前筛选条件，实现"所见即所得"的导出
 */
async function handleExport() {
  try {
    await store.exportProducts(keyword.value, categoryId.value)
    ElMessage.success('导出成功')
  } catch { ElMessage.error('导出失败') }
}

// ========== 分类选项 ==========

/** 从码值表加载商品分类选项 */
async function loadCategoryOptions() {
  try {
    categoryOptions.value = await dictApi.listByType('product_category') as any
  } catch { /* 加载失败使用空列表 */ }
}

// 组件挂载时初始化：先加载分类选项，再加载商品列表
onMounted(async () => {
  await loadCategoryOptions()
  fetchData()
})
</script>
