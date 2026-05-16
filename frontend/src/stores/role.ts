/**
 * @fileoverview 角色状态管理 Store
 *
 * 职责：管理角色列表、权限明细、加载状态，
 * 封装数据获取、权限查询、保存、删除等操作。
 */

import { defineStore } from 'pinia'
import { ref } from 'vue'
import { roleApi } from '@/api/role'
import type { Role, RolePermission, RoleSaveRequest } from '@/types/role'

export const useRoleStore = defineStore('role', () => {
  /** 角色列表 */
  const roles = ref<Role[]>([])
  /** 加载状态 */
  const loading = ref(false)

  /**
   * 获取角色列表（全量）
   */
  async function fetchRoles() {
    loading.value = true
    try {
      roles.value = await roleApi.list() as any
    } finally {
      loading.value = false
    }
  }

  /**
   * 获取指定角色的权限明细
   * @param roleId - 角色 ID
   * @returns 权限列表
   */
  async function getPermissions(roleId: number): Promise<RolePermission[]> {
    const res = await roleApi.getById(roleId) as any
    return res.permissions || []
  }

  /**
   * 保存角色（创建或更新）
   * @param data - 角色保存请求（含权限配置）
   * @param id - 编辑时传入的角色 ID
   */
  async function save(data: RoleSaveRequest, id?: number) {
    if (id) {
      await roleApi.update(id, data)
    } else {
      await roleApi.create(data)
    }
  }

  /**
   * 删除角色
   * @param id - 角色 ID
   */
  async function remove(id: number) {
    await roleApi.delete(id)
  }

  return { roles, loading, fetchRoles, getPermissions, save, remove }
})
