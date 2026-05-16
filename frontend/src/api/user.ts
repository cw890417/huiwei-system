/**
 * @fileoverview 用户管理 API 模块
 *
 * 职责：封装所有用户相关的 HTTP 请求方法，包括分页查询、增删改查。
 */

import api from './index'
import type { UserSaveRequest } from '@/types/user'

/**
 * 用户 API 模块
 */
export const userApi = {
  /**
   * 分页查询用户列表
   * @param params - 分页参数 { page, size, keyword?, tenantId? }
   * @returns Promise，解包后返回 { records: User[], total: number }
   */
  list(params: { page: number; size: number; keyword?: string; tenantId?: number }) {
    return api.get('/users', { params })
  },

  /**
   * 根据 ID 获取用户详情
   * @param id - 用户 ID
   */
  getById(id: number) {
    return api.get(`/users/${id}`)
  },

  /**
   * 创建用户
   * @param data - 用户保存请求
   */
  create(data: UserSaveRequest) {
    return api.post('/users', data)
  },

  /**
   * 更新用户
   * @param id - 用户 ID
   * @param data - 用户保存请求（密码选填）
   */
  update(id: number, data: UserSaveRequest) {
    return api.put(`/users/${id}`, data)
  },

  /**
   * 删除用户
   * @param id - 用户 ID
   */
  delete(id: number) {
    return api.delete(`/users/${id}`)
  }
}
