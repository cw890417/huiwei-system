/**
 * @fileoverview 角色管理 API 模块
 *
 * 职责：封装所有角色相关的 HTTP 请求方法，包括列表查询、详情（含权限）、增删改。
 */

import api from './index'
import type { RoleSaveRequest } from '@/types/role'

/**
 * 角色 API 模块
 */
export const roleApi = {
  /**
   * 获取角色列表（全量，不分页）
   * @returns Promise，解包后返回 Role[]
   */
  list() {
    return api.get('/roles')
  },

  /**
   * 根据 ID 获取角色详情，包括其权限列表
   * @param id - 角色 ID
   * @returns Promise，解包后返回 Role & { permissions: RolePermission[] }
   */
  getById(id: number) {
    return api.get(`/roles/${id}`)
  },

  /**
   * 创建角色
   * @param data - 角色保存请求（含权限配置）
   */
  create(data: RoleSaveRequest) {
    return api.post('/roles', data)
  },

  /**
   * 更新角色
   * @param id - 角色 ID
   * @param data - 角色保存请求（含权限配置）
   */
  update(id: number, data: RoleSaveRequest) {
    return api.put(`/roles/${id}`, data)
  },

  /**
   * 删除角色
   * @param id - 角色 ID
   */
  delete(id: number) {
    return api.delete(`/roles/${id}`)
  }
}
