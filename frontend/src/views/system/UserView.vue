<!--
  UserView.vue - 用户管理页面
  功能：用户的增删改查，支持按公司筛选、批量删除、
  角色/公司下拉选择。平台管理员可看到所有公司的用户。
-->
<template>
  <div class="page-content">
    <!-- 工具栏卡片 -->
    <div class="card">
      <div class="card-header">
        <div class="filters">
          <el-input v-model="keyword" placeholder="搜索用户名/姓名" clearable style="width: 220px" @keyup.enter="search" />
          <!-- 平台管理员可见的公司筛选下拉 -->
          <el-select v-if="isPlatformAdmin" v-model="filterTenantId" placeholder="所属公司" clearable style="width: 180px" @change="search">
            <el-option v-for="t in tenantOptions" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
          <el-button type="primary" @click="search">查询</el-button>
        </div>
        <div class="actions">
          <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
            批量删除{{ selectedIds.length > 0 ? ` (${selectedIds.length})` : '' }}
          </el-button>
          <el-button type="primary" @click="openDialog()">添加用户</el-button>
        </div>
      </div>
    </div>

    <!-- 表格卡片 -->
    <div class="card card--table">
      <el-table :data="store.users" v-loading="store.loading" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="username" label="用户名" min-width="120" show-overflow-tooltip />
        <el-table-column prop="realName" label="姓名" min-width="100" />
        <el-table-column prop="role" label="角色" min-width="100" />
        <el-table-column prop="expiredAt" label="到期时间" min-width="160" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="page" v-model:page-size="size"
        :total="store.total" layout="total, sizes, prev, pager, next"
        :page-sizes="[10, 20, 50]" @change="fetchData"
      />
    </div>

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
        <!-- 平台管理员可分配公司 -->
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
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { tenantApi } from '@/api/tenant'
import { roleApi } from '@/api/role'
import type { User } from '@/types/user'
import type { Tenant } from '@/types/tenant'
import type { Role } from '@/types/role'

const store = useUserStore()
const keyword = ref('')
const filterTenantId = ref<number | undefined>()
const page = ref(1)
const size = ref(20)
const selectedIds = ref<number[]>([])
const dialogVisible = ref(false)
const tenantOptions = ref<Tenant[]>([])
const roleOptions = ref<Role[]>([])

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

/** 表格多选变化 */
function handleSelectionChange(selection: User[]) {
  selectedIds.value = selection.map(r => r.id!)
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

/** 删除单个用户 */
async function handleDelete(row: User) {
  await ElMessageBox.confirm('确定删除该用户？', '确认', { type: 'warning' })
  try {
    await store.remove(row.id!)
    ElMessage.success('已删除')
    fetchData()
  } catch {
    ElMessage.error('删除失败')
  }
}

/** 批量删除选中用户 */
async function handleBatchDelete() {
  await ElMessageBox.confirm(`确定删除选中的 ${selectedIds.value.length} 个用户？`, '批量删除', { type: 'warning' })
  try {
    for (const id of selectedIds.value) {
      await store.remove(id)
    }
    ElMessage.success(`已删除 ${selectedIds.value.length} 个用户`)
    selectedIds.value = []
    fetchData()
  } catch {
    ElMessage.error('批量删除失败')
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
</script>
