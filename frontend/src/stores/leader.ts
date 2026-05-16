/**
 * @fileoverview 团长状态管理 Store（Pinia）
 *
 * 职责：管理团长模块的所有前端状态，包括：
 * - 团长列表数据（leaders）和总数（total）
 * - 加载状态（loading），用于控制 loading 动画/骨架屏
 * - 团长 CRUD 操作、Excel 导入导出等业务动作
 *
 * 采用 Pinia 的 Setup Store 语法（组合式 API 风格），
 * 使用 ref 定义响应式状态，使用普通 async function 定义动作。
 * 最后通过 return 暴露给组件使用。
 */

import { defineStore } from 'pinia'
import { ref } from 'vue'
import { leaderApi } from '@/api/leader'
import type { Leader } from '@/types/leader'

/**
 * 团长 Store
 *
 * 使用方式：
 * ```ts
 * import { useLeaderStore } from '@/stores/leader'
 * const leaderStore = useLeaderStore()
 * leaderStore.fetchLeaders({ page: 1, size: 20 })
 * ```
 *
 * 注意：Pinia 的 defineStore 第二个参数是 Setup 函数，
 * 返回的所有属性和方法都会暴露在 store 实例上，组件可以直接访问。
 */
export const useLeaderStore = defineStore('leader', () => {
  /** 团长列表数据（响应式数组） */
  const leaders = ref<Leader[]>([])
  /** 符合条件的团长总条数（分页用） */
  const total = ref(0)
  /** 是否正在加载数据，组件可根据此值显示 loading 状态 */
  const loading = ref(false)

  /**
   * 获取团长分页列表
   *
   * 核心流程：
   * 1. 将 loading 设为 true，通知 UI 显示加载中状态
   * 2. 调用 leaderApi.list 发起 HTTP 请求
   * 3. 请求成功后，将后端返回的分页数据写入 leaders 和 total
   * 4. 无论成功还是失败，finally 中都将 loading 恢复为 false
   *
   * 使用 try/finally 而非 try/catch：错误由调用方或全局拦截器处理，
   * 但 loading 状态必须保证恢复，所以使用 finally。
   *
   * @param params - 分页与筛选参数，与 leaderApi.list 的参数一致
   */
  async function fetchLeaders(params: { page: number; size: number; keyword?: string; deliveryType?: string }) {
    loading.value = true  // 开始加载：UI 显示 loading 动画
    try {
      // res 是响应拦截器解包后的数据，包含 { records, total }
      const res: any = await leaderApi.list(params)
      leaders.value = res.records  // 更新列表数据
      total.value = res.total      // 更新总条数（分页组件需要）
    } finally {
      // 无论请求成功或失败，都要关闭 loading 状态
      loading.value = false
    }
  }

  /**
   * 保存团长（新增或更新）
   *
   * 通过判断 data.id 是否存在来决定是新增还是编辑：
   * - 有 id：调用 update 接口，更新已有团长
   * - 无 id：调用 create 接口，创建新团长
   *
   * 这种模式避免了组件层需要关心调用哪个具体接口，
   * 只需传入数据对象即可。
   *
   * @param data - 团长数据，如果包含 id 则执行更新，否则执行新增
   */
  async function save(data: Leader) {
    if (data.id) {
      // 有 id 表示编辑现有团长
      await leaderApi.update(data.id, data)
    } else {
      // 无 id 表示新增团长
      await leaderApi.create(data)
    }
  }

  /**
   * 删除团长
   *
   * @param id - 要删除的团长 ID
   */
  async function remove(id: number) {
    await leaderApi.delete(id)
  }

  /**
   * 批量删除团长
   *
   * @param ids - 要删除的团长 ID 数组
   */
  async function removeBatch(ids: number[]) {
    await leaderApi.deleteBatch(ids)
  }

  /**
   * 批量导入团长（上传 Excel）
   *
   * 直接调用 leaderApi.importExcel，将返回值透传给调用方。
   * 调用方通常需要在导入成功后调用 fetchLeaders 刷新列表。
   *
   * @param file - Excel 文件对象
   * @returns Promise，返回导入结果 { successCount, failCount, errors }
   */
  async function importLeaders(file: File) {
    return await leaderApi.importExcel(file)
  }

  /**
   * 导出团长信息为 Excel 并触发浏览器下载
   *
   * 核心流程（浏览器端文件下载的经典模式）：
   * 1. 调用 leaderApi.exportExcel 获取 Excel 的二进制 blob 数据
   * 2. 使用 window.URL.createObjectURL 将 blob 转为临时 URL
   *    —— 这会生成类似 blob:http://... 的地址
   * 3. 创建一个隐藏的 <a> 标签，设置 href 为该 URL
   * 4. 设置 download 属性指定下载文件名
   * 5. 程序化触发 click 事件，浏览器自动开始下载
   * 6. 下载完成后，调用 revokeObjectURL 释放内存
   *
   * @param keyword - 可选，按关键字筛选导出
   * @param deliveryType - 可选，按配送类型筛选导出
   */
  async function exportLeaders(keyword?: string, deliveryType?: string) {
    // 获取 Excel 二进制 blob 数据
    const blob = await leaderApi.exportExcel({ keyword, deliveryType }) as unknown as Blob
    // 将 Blob 转换为浏览器可访问的临时 URL
    const url = window.URL.createObjectURL(blob)
    // 创建隐藏的下载链接
    const a = document.createElement('a')
    a.href = url
    a.download = '团长信息.xlsx'  // 设置下载文件名
    a.click()  // 触发下载
    // 释放 URL 对象占用的内存
    window.URL.revokeObjectURL(url)
  }

  // 将状态和方法暴露给组件
  return { leaders, total, loading, fetchLeaders, save, remove, removeBatch, importLeaders, exportLeaders }
})
