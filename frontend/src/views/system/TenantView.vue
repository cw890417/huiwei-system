<!--
  TenantView.vue - 公司管理页面
  功能：公司（租户）的增删改查，创建时可同时设置管理员账号。
  采用卡片+表格+弹窗的标准管理模式。
-->
<template>
  <div class="page-content">
    <!-- 工具栏卡片：搜索 + 操作按钮 -->
    <div class="card">
      <div class="card-header">
        <div class="filters">
          <el-input v-model="keyword" placeholder="搜索公司名" clearable style="width: 200px" @keyup.enter="search" />
          <el-button type="primary" @click="search">查询</el-button>
        </div>
        <div class="actions">
          <el-button type="primary" @click="openDialog()">添加公司</el-button>
        </div>
      </div>
    </div>

    <!-- 表格卡片 -->
    <div class="card card--table">
      <el-table :data="store.tenants" v-loading="store.loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="公司名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="contactName" label="联系人" min-width="100" />
        <el-table-column prop="contactPhone" label="联系电话" min-width="120" />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useTenantStore } from '@/stores/tenant'
import type { Tenant } from '@/types/tenant'

const store = useTenantStore()
const keyword = ref('')
const page = ref(1)
const size = ref(20)
const dialogVisible = ref(false)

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
    // 新建时携带管理员信息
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

/** 删除公司（级联删除用户和角色） */
async function handleDelete(row: Tenant) {
  await ElMessageBox.confirm('确定删除该公司？将同时删除其所有用户和角色', '确认', { type: 'warning' })
  try {
    await store.remove(row.id!)
    ElMessage.success('已删除')
    fetchData()
  } catch {
    ElMessage.error('删除失败')
  }
}

onMounted(() => fetchData())
</script>
