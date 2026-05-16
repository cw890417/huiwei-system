<!--
  RoleView.vue - 角色管理页面
  功能：角色的增删改查，支持为每个角色配置模块级权限（无权限/只读/读写）。
  权限配置面板从菜单树动态渲染，叶子节点（有 module）显示权限 radio。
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
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑角色' : '添加角色'" width="700px" @close="resetForm">
      <el-form :model="form" label-width="100px">
        <el-form-item label="角色名称" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" />
        </el-form-item>
        <el-form-item label="模块权限" required>
          <template v-for="item in menuTree" :key="item.id">
            <!-- 叶子节点：显示权限 radio 行 -->
            <div v-if="!item.children || item.children.length === 0" class="perm-row">
              <span class="perm-label">{{ item.name }}</span>
              <el-radio-group v-model="permMap[item.module!]" v-if="item.module">
                <el-radio value="">无权限</el-radio>
                <el-radio value="r">只读</el-radio>
                <el-radio value="rw">读写</el-radio>
              </el-radio-group>
            </div>
            <!-- 有子节点的分组 -->
            <template v-else>
              <div class="perm-group-title">{{ item.name }}</div>
              <div v-for="child in item.children" :key="child.id" class="perm-row">
                <span class="perm-label" style="padding-left: 24px;">{{ child.name }}</span>
                <el-radio-group v-model="permMap[child.module!]" v-if="child.module">
                  <el-radio value="">无权限</el-radio>
                  <el-radio value="r">只读</el-radio>
                  <el-radio value="rw">读写</el-radio>
                </el-radio-group>
              </div>
            </template>
          </template>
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
import { menuApi } from '@/api/menu'
import type { Role } from '@/types/role'
import type { MenuNode } from '@/types/menu'

const store = useRoleStore()
const dialogVisible = ref(false)

/** 全量菜单树（用于渲染权限配置面板） */
const menuTree = ref<MenuNode[]>([])

/** 权限映射：module → permLevel（'' | 'r' | 'rw'） */
const permMap = reactive<Record<string, string>>({})

/** 默认权限映射：从全量菜单树中提取所有叶子模块 */
function buildDefaultPermMap(tree: MenuNode[]): Record<string, string> {
  const map: Record<string, string> = {}
  function walk(nodes: MenuNode[]) {
    for (const n of nodes) {
      if (n.module && (!n.children || n.children.length === 0)) {
        map[n.module] = ''
      }
      if (n.children && n.children.length > 0) walk(n.children)
    }
  }
  walk(tree)
  return map
}

/** 加载全量菜单树 */
async function loadMenuTree() {
  try {
    menuTree.value = await menuApi.list()
    // 初始化权限映射（合并默认值，保留已有值）
    const defaults = buildDefaultPermMap(menuTree.value)
    for (const [k] of Object.entries(defaults)) {
      if (!(k in permMap)) permMap[k] = ''
    }
  } catch { /* 加载失败保持空面板 */ }
}

/** 表单默认值 */
const defaultForm = { name: '', description: '' }
const form = reactive<Record<string, any>>({ ...defaultForm })

/** 重置表单和权限映射 */
function resetForm() {
  Object.assign(form, { ...defaultForm })
  const defaults = buildDefaultPermMap(menuTree.value)
  Object.assign(permMap, defaults)
}

/** 从后端获取角色列表 */
function fetchData() { store.fetchRoles() }

/** 打开添加/编辑弹窗 */
async function openDialog(role?: Role) {
  resetForm()
  // 确保菜单树已加载
  if (menuTree.value.length === 0) await loadMenuTree()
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
    .filter(([, v]) => v)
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

onMounted(() => {
  fetchData()
  loadMenuTree()
})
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

/* 分组标题（有子节点的菜单名） */
.perm-group-title {
  font-size: 14px;
  font-weight: 600;
  color: #111827;
  padding: 12px 0 6px;
  margin-top: 4px;
  border-bottom: 1px solid #e5e7eb;
}
</style>
