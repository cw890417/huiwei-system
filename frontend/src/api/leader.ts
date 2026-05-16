/**
 * @fileoverview 团长（Leader）相关 API
 *
 * 职责：封装所有与团长管理相关的 HTTP 请求方法，包括：
 * - 分页列表查询（支持关键字搜索和配送类型筛选）
 * - 新增/编辑/删除团长
 * - 批量导入（Excel 上传）/ 批量导出（Excel 下载）
 *
 * 所有方法通过导入的全局 api 实例发起请求，
 * 请求和响应处理（认证、错误处理等）由 api 实例的拦截器统一完成。
 */

import api from './index'
import type { Leader } from '@/types/leader'

/**
 * 团长 API 模块
 * 将相关接口聚合为对象，调用方式如：leaderApi.list(params)、leaderApi.delete(id)
 */
export const leaderApi = {
  /**
   * 获取团长分页列表
   *
   * 查询参数以 query string 形式附加到 URL 后面，因为是 GET 请求。
   * 响应拦截器已将 { code, data, message } 解包为 data，所以这里拿到的是
   * { records: Leader[], total: number } 形式的分页数据。
   *
   * @param params - 分页与筛选参数
   * @param params.page - 当前页码（从 1 开始）
   * @param params.size - 每页条数
   * @param params.keyword - 可选，搜索关键字（模糊匹配团长姓名、微信名等）
   * @param params.deliveryType - 可选，配送类型筛选
   * @returns Promise，返回分页数据对象 { records, total }
   *
   * 请求：GET /api/v1/leaders?page=1&size=20&keyword=xxx
   */
  list(params: { page: number; size: number; keyword?: string; deliveryType?: string }) {
    return api.get('/leaders', { params })
  },

  /**
   * 根据 ID 获取单个团长详情
   *
   * @param id - 团长 ID
   * @returns Promise，返回团长详细信息对象
   *
   * 请求：GET /api/v1/leaders/:id
   */
  getById(id: number) {
    return api.get(`/leaders/${id}`)
  },

  /**
   * 新增团长
   *
   * @param data - 团长数据对象（不含 id，由后端自动生成）
   * @returns Promise，返回创建成功的团长对象（包含后端生成的 id）
   *
   * 请求：POST /api/v1/leaders
   * 请求体：JSON 格式的团长信息
   */
  create(data: Leader) {
    return api.post('/leaders', data)
  },

  /**
   * 更新团长信息
   *
   * @param id - 要更新的团长 ID
   * @param data - 更新后的团长数据（包含 id 在内的完整数据）
   * @returns Promise，返回更新后的团长对象
   *
   * 请求：PUT /api/v1/leaders/:id
   */
  update(id: number, data: Leader) {
    return api.put(`/leaders/${id}`, data)
  },

  /**
   * 删除团长
   *
   * @param id - 要删除的团长 ID
   * @returns Promise，成功后无返回值（通常用于触发列表刷新）
   *
   * 请求：DELETE /api/v1/leaders/:id
   */
  delete(id: number) {
    return api.delete(`/leaders/${id}`)
  },

  /**
   * 批量删除团长
   *
   * @param ids - 要删除的团长 ID 数组
   * @returns Promise，返回删除条数
   *
   * 请求：DELETE /api/v1/leaders/batch
   * 请求体：JSON 数组 [1, 2, 3]
   */
  deleteBatch(ids: number[]) {
    return api.delete('/leaders/batch', { data: { ids } })
  },

  /**
   * 批量导入团长（上传 Excel 文件）
   *
   * 使用 FormData 包裹文件，Content-Type 设为 multipart/form-data。
   * 注意：axios 会自动设置 multipart/form-data 的 boundary，所以只需指定类型头。
   *
   * @param file - 用户选择的 Excel 文件对象（来自 <input type="file">）
   * @returns Promise，返回导入结果（成功条数、失败条数等）
   *
   * 请求：POST /api/v1/leaders/import
   * 请求体：multipart/form-data，包含 file 字段
   */
  importExcel(file: File) {
    // 构造 form-data 格式的请求体，将文件放入 file 字段
    const formData = new FormData()
    formData.append('file', file)
    // 文件上传需要覆盖默认的 application/json 头
    return api.post('/leaders/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  /**
   * 导出团长信息为 Excel 文件
   *
   * responseType 设为 'blob'，告诉 axios 以二进制流方式接收响应。
   * 响应拦截器检测到 blob 类型后会跳过 JSON 解包，直接返回原始数据，
   * 调用方（store）负责将 blob 转为 URL 并触发浏览器下载。
   *
   * @param params - 可选筛选条件，只导出符合条件的数据
   * @param params.keyword - 可选，按关键字筛选导出
   * @param params.deliveryType - 可选，按配送类型筛选导出
   * @returns Promise<Blob>，返回 Excel 文件的二进制 blob 数据
   *
   * 请求：GET /api/v1/leaders/export?keyword=xxx
   */
  exportExcel(params?: { keyword?: string; deliveryType?: string }) {
    return api.get('/leaders/export', {
      params,
      responseType: 'blob'  // 关键配置：以 blob 类型接收响应
    })
  }
}
