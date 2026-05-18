<!--
  TenantView.vue - 公司管理页面
  功能：公司（租户）的增删改查，创建时可同时设置管理员账号。
  采用 SearchCard + DataTable 统一模板。
-->
<template>
  <div class="page-content page-split">
    <!-- 可折叠搜索卡片 -->
    <SearchCard v-model:collapsed="searchCollapsed" @search="search" @reset="resetSearch">
      <el-input v-model="keyword" placeholder="搜索公司名" clearable style="width: 200px" @keyup.enter="search" />
    </SearchCard>

    <!-- 统一数据表格 -->
    <DataTable
      title="公司列表"
      :data="store.tenants"
      :loading="store.loading"
      :total="store.total"
      v-model:page="page"
      v-model:size="size"
      @refresh="fetchData"
      @page-change="fetchData"
    >
      <template #actions>
        <el-button type="primary" @click="openDialog()">添加公司</el-button>
      </template>

      <el-table-column prop="id" label="ID" width="70" align="center" sortable />
      <el-table-column prop="name" label="公司名称" min-width="150" align="center" show-overflow-tooltip sortable />
      <el-table-column prop="contactName" label="联系人" min-width="100" align="center" sortable />
      <el-table-column prop="contactPhone" label="联系电话" min-width="120" align="center" sortable />
      <el-table-column prop="expiredAt" label="到期时间" min-width="160" align="center" :formatter="formatDateTime" sortable />
      <el-table-column prop="status" label="状态" width="80" align="center" sortable>
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" align="center" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" :type="row.status === 1 ? 'warning' : 'success'" @click="handleToggleStatus(row)">
            {{ row.status === 1 ? '停用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>
    </DataTable>

    <!-- 添加/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑公司' : '添加公司'" width="550px" @close="resetForm">
      <el-form :model="form" label-width="120px">
        <el-form-item label="公司名称" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="form.contactName" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.contactPhone" />
        </el-form-item>
        <el-form-item label="到期时间">
          <el-date-picker v-model="form.expiredAt" type="datetime" placeholder="选择到期时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.statusBool" active-text="启用" inactive-text="禁用" />
        </el-form-item>

        <!-- 新建公司时可同时创建管理员账号 -->
        <template v-if="!form.id">
          <el-divider content-position="left">管理员账号</el-divider>
          <el-form-item label="管理员用户名" required>
            <el-input v-model="form.adminUsername" />
          </el-form-item>
          <el-form-item label="管理员密码" required>
            <el-input v-model="form.adminPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="管理员姓名" required>
            <el-input v-model="form.adminRealName" />
          </el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onActivated } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useTenantStore } from '@/stores/tenant'
import { formatDateTime } from '@/utils/format'
import SearchCard from '@/components/common/SearchCard.vue'
import DataTable from '@/components/common/DataTable.vue'
import type { Tenant } from '@/types/tenant'

defineOptions({ name: 'Tenants' })

const store = useTenantStore()
const keyword = ref('')
const page = ref(1)
const size = ref(20)
const dialogVisible = ref(false)
const searchCollapsed = ref(false)

/** 表单默认值 */
const defaultForm = {
  name: '', contactName: '', contactPhone: '', expiredAt: null as string | null,
  statusBool: true, adminUsername: '', adminPassword: '', adminRealName: ''
}
const form = reactive<Record<string, any>>({ ...defaultForm })

/** 重置表单到默认值 */
function resetForm() { Object.assign(form, { ...defaultForm }) }

/** 从后端获取数据 */
function fetchData() {
  store.fetchTenants({ page: page.value, size: size.value, keyword: keyword.value })
}

/** 搜索（重置到第一页） */
function search() { page.value = 1; fetchData() }

/** 重置搜索条件 */
function resetSearch() {
  keyword.value = ''
  page.value = 1
  fetchData()
}

/** 打开添加/编辑弹窗 */
function openDialog(tenant?: Tenant) {
  if (tenant) {
    Object.assign(form, {
      id: tenant.id, name: tenant.name, contactName: tenant.contactName,
      contactPhone: tenant.contactPhone, expiredAt: tenant.expiredAt,
      statusBool: tenant.status === 1
    })
  } else {
    resetForm()
  }
  dialogVisible.value = true
}

/** 保存公司 */
async function handleSave() {
  if (!form.name) return ElMessage.warning('公司名称不能为空')
  if (!form.id) {
    if (!form.adminUsername) return ElMessage.warning('管理员用户名不能为空')
    if (!form.adminPassword) return ElMessage.warning('管理员密码不能为空')
    if (!form.adminRealName) return ElMessage.warning('管理员姓名不能为空')
  }
  try {
    const payload: any = {
      name: form.name, contactName: form.contactName,
      contactPhone: form.contactPhone, expiredAt: form.expiredAt,
      status: form.statusBool ? 1 : 0
    }
    if (!form.id) {
      payload.adminUsername = form.adminUsername
      payload.adminPassword = form.adminPassword
      payload.adminRealName = form.adminRealName
    }
    await store.save(payload, form.id)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchData()
  } catch {
    // 错误由拦截器统一提示
  }
}

/** 切换公司启用/停用状态 */
async function handleToggleStatus(row: Tenant) {
  const newStatus = row.status === 1 ? 0 : 1
  const action = newStatus === 0 ? '停用' : '启用'
  await ElMessageBox.confirm(`确定${action}公司「${row.name}」吗？`, '确认', { type: 'warning' })
  try {
    await store.save({ status: newStatus }, row.id)
    ElMessage.success(`已${action}`)
    fetchData()
  } catch {
    ElMessage.error(`${action}失败`)
  }
}

onMounted(() => fetchData())

/** keep-alive 激活时刷新数据 */
onActivated(() => {
  fetchData()
})
</script>
