/**
 * @fileoverview 租户（公司）状态管理 Store
 *
 * 职责：管理租户列表数据、分页、加载状态，
 * 封装数据获取、保存、删除等操作，供 TenantView 和其他组件消费。
 *
 * 使用 Pinia 的 Composition API 风格（setup store），
 * 所有状态和方法均通过 defineStore 返回。
 */

import { defineStore } from 'pinia'
import { ref } from 'vue'
import { tenantApi } from '@/api/tenant'
import type { Tenant } from '@/types/tenant'

export const useTenantStore = defineStore('tenant', () => {
  /** 租户列表 */
  const tenants = ref<Tenant[]>([])
  /** 总条数 */
  const total = ref(0)
  /** 加载状态 */
  const loading = ref(false)

  /**
   * 分页获取租户列表
   * @param params - { page, size, keyword? }
   */
  async function fetchTenants(params: { page: number; size: number; keyword?: string }) {
    loading.value = true
    try {
      const res = await tenantApi.list(params) as any
      tenants.value = res.records
      total.value = res.total
    } finally {
      loading.value = false
    }
  }

  /**
   * 保存租户（创建或更新）
   * @param data - 租户数据
   * @param id - 编辑时传入的租户 ID，创建时为空
   */
  async function save(data: any, id?: number) {
    if (id) {
      await tenantApi.update(id, data)
    } else {
      await tenantApi.create(data)
    }
  }

  /**
   * 删除租户
   * @param id - 租户 ID
   */
  async function remove(id: number) {
    await tenantApi.delete(id)
  }

  return { tenants, total, loading, fetchTenants, save, remove }
})
