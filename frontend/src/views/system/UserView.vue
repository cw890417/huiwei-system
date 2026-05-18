<!--
  UserView.vue - 用户管理页面
  功能：用户的增删改查，支持按公司筛选、
  角色/公司下拉选择。平台管理员可看到所有公司的用户。
-->
<template>
  <div class="page-content page-split">
    <!-- 可折叠搜索卡片 -->
    <SearchCard v-model:collapsed="searchCollapsed" @search="search" @reset="resetSearch">
      <el-input v-model="keyword" placeholder="搜索用户名/姓名" clearable style="width: 220px" @keyup.enter="search" />
      <el-select v-if="isPlatformAdmin" v-model="filterTenantId" placeholder="所属公司" clearable style="width: 180px" @change="search">
        <el-option v-for="t in tenantOptions" :key="t.id" :label="t.name" :value="t.id" />
      </el-select>
    </SearchCard>

    <!-- 统一数据表格 -->
    <DataTable
      title="用户列表"
      :data="store.users"
      :loading="store.loading"
      :total="store.total"
      v-model:page="page"
      v-model:size="size"
      @refresh="fetchData"
      @page-change="fetchData"
    >
      <template #actions>
        <el-button type="primary" @click="openDialog()">添加用户</el-button>
      </template>

      <el-table-column prop="username" label="用户名" min-width="120" align="center" show-overflow-tooltip sortable />
      <el-table-column prop="realName" label="姓名" min-width="100" align="center" sortable />
      <el-table-column prop="role" label="角色" min-width="100" align="center" sortable />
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
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑用户' : '添加用户'" width="500px" @close="resetForm">
      <el-form :model="form" label-width="100px">
        <el-form-item label="用户名" required>
          <el-input v-model="form.username" />
        </el-form-item>
        <el-form-item label="密码" :required="!form.id">
          <el-input v-model="form.password" type="password" show-password :placeholder="form.id ? '留空则不修改' : '请输入密码'" />
        </el-form-item>
        <el-form-item label="姓名" required>
          <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item v-if="isPlatformAdmin" label="所属公司">
          <el-select v-model="form.tenantId" clearable style="width:100%">
            <el-option v-for="t in tenantOptions" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="角色" required>
          <el-select v-model="form.roleId" style="width:100%">
            <el-option v-for="r in roleOptions" :key="r.id" :label="r.name" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="到期时间">
          <el-date-picker v-model="form.expiredAt" type="datetime" placeholder="选择到期时间" style="width:100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.statusBool" active-text="启用" inactive-text="禁用" />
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
import { ref, computed, onMounted, onActivated } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { tenantApi } from '@/api/tenant'
import { roleApi } from '@/api/role'
import { formatDateTime } from '@/utils/format'
import SearchCard from '@/components/common/SearchCard.vue'
import DataTable from '@/components/common/DataTable.vue'
import type { User } from '@/types/user'
import type { Tenant } from '@/types/tenant'
import type { Role } from '@/types/role'

defineOptions({ name: 'Users' })

const store = useUserStore()
const keyword = ref('')
const filterTenantId = ref<number | undefined>()
const page = ref(1)
const size = ref(20)
const dialogVisible = ref(false)
const tenantOptions = ref<Tenant[]>([])
const roleOptions = ref<Role[]>([])
const searchCollapsed = ref(false)

/** 判断当前用户是否为平台管理员（role === 'admin'） */
const isPlatformAdmin = computed(() => {
  try {
    const u = JSON.parse(localStorage.getItem('user') || '{}')
    return u.role === 'admin'
  } catch { return false }
})

/** 表单默认值 */
const defaultForm = {
  username: '', password: '', realName: '', tenantId: null as number | null,
  role: 'viewer', roleId: null as number | null, expiredAt: null as string | null, statusBool: true
}
const form = ref<Record<string, any>>({ ...defaultForm })

/** 重置表单 */
function resetForm() { form.value = { ...defaultForm } }

/** 从后端获取用户数据 */
function fetchData() {
  store.fetchUsers({ page: page.value, size: size.value, keyword: keyword.value, tenantId: filterTenantId.value })
}

/** 搜索（重置到第一页） */
function search() { page.value = 1; fetchData() }

/** 重置搜索条件 */
function resetSearch() {
  keyword.value = ''
  filterTenantId.value = undefined
  page.value = 1
  fetchData()
}

/** 切换用户启用/停用状态 */
async function handleToggleStatus(row: User) {
  const newStatus = row.status === 1 ? 0 : 1
  const action = newStatus === 0 ? '停用' : '启用'
  await ElMessageBox.confirm(`确定${action}用户「${row.username}」吗？`, '确认', { type: 'warning' })
  try {
    await store.save({ username: row.username, realName: row.realName || '', role: row.role, status: newStatus }, row.id)
    ElMessage.success(`已${action}`)
    fetchData()
  } catch {
    ElMessage.error(`${action}失败`)
  }
}

/** 打开添加/编辑弹窗 */
function openDialog(user?: User) {
  if (user) {
    form.value = {
      id: user.id, username: user.username, password: '',
      realName: user.realName || '', tenantId: user.tenantId,
      role: user.role, roleId: user.roleId,
      expiredAt: user.expiredAt, statusBool: user.status === 1
    }
  } else {
    resetForm()
  }
  dialogVisible.value = true
}

/** 保存用户 */
async function handleSave() {
  if (!form.value.username.trim()) return ElMessage.warning('用户名不能为空')
  if (!form.value.id && !form.value.password) return ElMessage.warning('密码不能为空')
  if (!form.value.realName.trim()) return ElMessage.warning('姓名不能为空')
  if (!form.value.roleId) return ElMessage.warning('请选择角色')
  try {
    const payload: any = {
      username: form.value.username, realName: form.value.realName,
      role: form.value.role, roleId: form.value.roleId,
      expiredAt: form.value.expiredAt, status: form.value.statusBool ? 1 : 0
    }
    if (form.value.password) payload.password = form.value.password
    if (isPlatformAdmin.value) payload.tenantId = form.value.tenantId
    await store.save(payload, form.value.id)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchData()
  } catch {
    // 错误由拦截器统一提示
  }
}

/** 加载下拉选项（公司列表、角色列表） */
async function loadOptions() {
  try {
    tenantOptions.value = (await tenantApi.list({ page: 1, size: 100 }) as any).records
  } catch {
    // 非平台管理员可能无权限，静默处理
  }
  try {
    roleOptions.value = await roleApi.list() as any
  } catch {
    // 静默处理
  }
}

onMounted(async () => {
  await loadOptions()
  fetchData()
})

/** keep-alive 激活时刷新数据 */
onActivated(() => {
  fetchData()
})
</script>
