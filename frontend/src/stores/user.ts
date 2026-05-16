/**
 * @fileoverview 用户状态管理 Store
 *
 * 职责：管理用户列表数据、分页、加载状态，
 * 封装数据获取、保存、删除等操作。
 */

import { defineStore } from 'pinia'
import { ref } from 'vue'
import { userApi } from '@/api/user'
import type { User, UserSaveRequest } from '@/types/user'

export const useUserStore = defineStore('user', () => {
  /** 用户列表 */
  const users = ref<User[]>([])
  /** 总条数 */
  const total = ref(0)
  /** 加载状态 */
  const loading = ref(false)

  /**
   * 分页获取用户列表
   * @param params - { page, size, keyword?, tenantId? }
   */
  async function fetchUsers(params: { page: number; size: number; keyword?: string; tenantId?: number }) {
    loading.value = true
    try {
      const res = await userApi.list(params) as any
      users.value = res.records
      total.value = res.total
    } finally {
      loading.value = false
    }
  }

  /**
   * 保存用户（创建或更新）
   * @param data - 用户保存请求
   * @param id - 编辑时传入的用户 ID
   */
  async function save(data: UserSaveRequest, id?: number) {
    if (id) {
      await userApi.update(id, data)
    } else {
      await userApi.create(data)
    }
  }

  /**
   * 删除用户
   * @param id - 用户 ID
   */
  async function remove(id: number) {
    await userApi.delete(id)
  }

  return { users, total, loading, fetchUsers, save, remove }
})
