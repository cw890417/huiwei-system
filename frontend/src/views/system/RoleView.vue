<!--
  RoleView.vue - 角色管理页面
  功能：角色的增删改查，支持为每个角色配置模块级权限（无权限/只读/读写）。
  模块列表与导航菜单一一对应。
-->
<template>
  <div class="page-content">
    <!-- 工具栏卡片 -->
    <div class="card">
      <div class="card-header">
        <div class="actions" style="margin-left: auto;">
          <el-button type="primary" @click="openDialog()">添加角色</el-button>
        </div>
      </div>
    </div>

    <!-- 表格卡片 -->
    <div class="card card--table">
      <el-table :data="store.roles" v-loading="store.loading">
        <el-table-column prop="name" label="角色名称" min-width="150" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="160" align="center" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 添加/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑角色' : '添加角色'" width="600px" @close="resetForm">
      <el-form :model="form" label-width="100px">
        <el-form-item label="角色名称" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" />
        </el-form-item>
        <el-form-item label="模块权限" required>
          <div v-for="m in modules" :key="m.key" class="perm-row">
            <span class="perm-label">{{ m.label }}</span>
            <el-radio-group v-model="permMap[m.key]">
              <el-radio value="">无权限</el-radio>
              <el-radio value="r">只读</el-radio>
              <el-radio value="rw">读写</el-radio>
            </el-radio-group>
          </div>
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRoleStore } from '@/stores/role'
import type { Role } from '@/types/role'

const store = useRoleStore()
const dialogVisible = ref(false)

/** 系统中可分配权限的模块列表，与侧边栏导航一一对应 */
const modules = [
  { key: 'dashboard', label: '工作台' },
  { key: 'inventory', label: '库存管理' },
  { key: 'leaders', label: '团长信息' },
  { key: 'orders', label: '订单处理' },
  { key: 'products', label: '商品管理' },
  { key: 'packing', label: '打包清单' },
  { key: 'shipping', label: '物流配送' },
  { key: 'finance', label: '财务中心' },
  { key: 'history', label: '历史查询' },
  { key: 'aftersales', label: '售后管理' },
  { key: 'dict', label: '码值管理' }
]

/** 默认权限映射：所有模块初始为无权限（空字符串） */
const defaultPermMap: Record<string, string> = {}
modules.forEach(m => { defaultPermMap[m.key] = '' })
const permMap = reactive<Record<string, string>>({ ...defaultPermMap })

/** 表单默认值 */
const defaultForm = { name: '', description: '' }
const form = reactive<Record<string, any>>({ ...defaultForm })

/** 重置表单和权限映射 */
function resetForm() {
  Object.assign(form, { ...defaultForm })
  Object.assign(permMap, { ...defaultPermMap })
}

/** 从后端获取角色列表 */
function fetchData() { store.fetchRoles() }

/** 打开添加/编辑弹窗 */
async function openDialog(role?: Role) {
  resetForm()
  if (role) {
    form.id = role.id
    form.name = role.name
    form.description = role.description
    // 加载该角色已有的权限配置，回填到权限映射
    try {
      const perms = await store.getPermissions(role.id!)
      perms.forEach(p => { permMap[p.module] = p.permLevel })
    } catch {
      // 加载失败则保留默认（全部无权限）
    }
  }
  dialogVisible.value = true
}

/** 保存角色 */
async function handleSave() {
  if (!form.name.trim()) return ElMessage.warning('角色名称不能为空')
  // 将权限映射转换为后端所需的字符串数组格式 ["module:level", ...]
  const permissions = Object.entries(permMap)
    .filter(([, v]) => v)  // 过滤掉无权限的模块
    .map(([k, v]) => `${k}:${v}`)
  if (permissions.length === 0) return ElMessage.warning('请至少配置一个模块权限')
  try {
    await store.save({ name: form.name, description: form.description, permissions }, form.id)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchData()
  } catch {
    // 错误由拦截器统一提示
  }
}

/** 删除角色 */
async function handleDelete(row: Role) {
  await ElMessageBox.confirm('确定删除该角色？', '确认', { type: 'warning' })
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

<style scoped>
/* 权限行：label 和 radio-group 两端对齐 */
.perm-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

/* 权限模块标签 */
.perm-label {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
  min-width: 80px;
}
</style>
