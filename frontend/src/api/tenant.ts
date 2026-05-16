/**
 * @fileoverview 租户（公司）管理 API 模块
 *
 * 职责：封装所有租户相关的 HTTP 请求方法，包括分页查询、增删改查。
 * 所有请求通过已配置好的 api 实例发送，自动携带 token 和处理 401。
 */

import api from './index'
import type { Tenant } from '@/types/tenant'

/**
 * 租户 API 模块
 * 通过对象字面量将相关接口聚合在一起，便于调用方按命名空间使用。
 */
export const tenantApi = {
  /**
   * 分页查询租户列表
   * @param params - 分页参数 { page, size, keyword? }
   * @returns Promise，解包后返回 { records: Tenant[], total: number }
   */
  list(params: { page: number; size: number; keyword?: string }) {
    return api.get('/tenants', { params })
  },

  /**
   * 根据 ID 获取租户详情
   * @param id - 租户 ID
   */
  getById(id: number) {
    return api.get(`/tenants/${id}`)
  },

  /**
   * 创建租户
   * @param data - 租户数据
   */
  create(data: any) {
    return api.post('/tenants', data)
  },

  /**
   * 更新租户
   * @param id - 租户 ID
   * @param data - 要更新的字段
   */
  update(id: number, data: Partial<Tenant>) {
    return api.put(`/tenants/${id}`, data)
  },

  /**
   * 删除租户（会级联删除其下用户和角色）
   * @param id - 租户 ID
   */
  delete(id: number) {
    return api.delete(`/tenants/${id}`)
  }
}
