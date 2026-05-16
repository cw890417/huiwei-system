/**
 * @fileoverview 商品（Product）与分类（Category）相关 API
 *
 * 职责：封装所有与商品管理和商品分类相关的 HTTP 请求方法，包括：
 * - 商品 CRUD（增删改查）、分页列表、Excel 导入
 * - 商品分类 CRUD、分类列表
 *
 * 该模块将两个紧密关联的实体（商品 + 分类）放在同一个 API 文件中，
 * 因为分类是商品的从属属性，在商品管理页中通常需要联动使用。
 */

import api from './index'
import type { Product, Category } from '@/types/product'

/**
 * 商品与分类 API 模块
 * 包含两个实体组：商品相关接口和分类相关接口
 */
export const productApi = {
  // ==================== 商品相关接口 ====================

  /**
   * 获取商品分页列表
   *
   * @param params - 分页与筛选参数
   * @param params.page - 当前页码（从 1 开始）
   * @param params.size - 每页条数
   * @param params.keyword - 可选，搜索关键字（模糊匹配商品名称、编码等）
   * @param params.categoryId - 可选，按分类 ID 筛选商品
   * @returns Promise，返回分页数据对象 { records: Product[], total: number }
   *
   * 请求：GET /api/v1/products?page=1&size=20&keyword=xxx&categoryId=1
   */
  list(params: { page: number; size: number; keyword?: string; categoryId?: number }) {
    return api.get('/products', { params })
  },

  /**
   * 根据 ID 获取单个商品详情
   *
   * @param id - 商品 ID
   * @returns Promise，返回商品详细信息
   *
   * 请求：GET /api/v1/products/:id
   */
  getById(id: number) {
    return api.get(`/products/${id}`)
  },

  /**
   * 新增商品
   *
   * @param data - 商品数据对象（id 可选，通常由后端自动生成）
   * @returns Promise，返回创建成功的商品
   *
   * 请求：POST /api/v1/products
   */
  create(data: Product) {
    return api.post('/products', data)
  },

  /**
   * 更新商品信息
   *
   * @param id - 商品 ID
   * @param data - 更新后的商品数据
   * @returns Promise，返回更新后的商品
   *
   * 请求：PUT /api/v1/products/:id
   */
  update(id: number, data: Product) {
    return api.put(`/products/${id}`, data)
  },

  /**
   * 删除商品
   *
   * @param id - 商品 ID
   * @returns Promise
   *
   * 请求：DELETE /api/v1/products/:id
   */
  delete(id: number) {
    return api.delete(`/products/${id}`)
  },

  /**
   * 批量删除商品
   *
   * @param ids - 要删除的商品 ID 数组
   * @returns Promise，返回删除条数
   *
   * 请求：DELETE /api/v1/products/batch
   * 请求体：JSON 数组 [1, 2, 3]
   */
  deleteBatch(ids: number[]) {
    return api.delete('/products/batch', { data: { ids } })
  },

  /**
   * 导出商品信息为 Excel 文件
   *
   * responseType 设为 'blob'，告诉 axios 以二进制流方式接收响应。
   * 响应拦截器检测到 blob 类型后会跳过 JSON 解包，直接返回原始数据，
   * 调用方（store）负责将 blob 转为 URL 并触发浏览器下载。
   *
   * @param params - 可选筛选条件，只导出符合条件的数据
   * @param params.keyword - 可选，按商品名称筛选导出
   * @param params.categoryId - 可选，按分类 ID 筛选导出
   * @returns Promise<Blob>，返回 Excel 文件的二进制 blob 数据
   *
   * 请求：GET /api/v1/products/export?keyword=xxx&categoryId=1
   */
  exportExcel(params?: { keyword?: string; categoryId?: number }) {
    return api.get('/products/export', {
      params,
      responseType: 'blob'  // 关键配置：以 blob 类型接收响应
    })
  },

  /**
   * 批量导入商品（Excel 文件上传）
   *
   * 逻辑与团长导入完全一致：通过 FormData 包装文件，更改 Content-Type 为 multipart/form-data。
   *
   * @param file - 用户选择的 Excel 文件
   * @returns Promise，返回导入结果
   *
   * 请求：POST /api/v1/products/import
   */
  importExcel(file: File) {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/products/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  // ==================== 商品分类相关接口 ====================

  /**
   * 获取所有商品分类列表（不分页）
   *
   * 分类数量通常较少（几十个），所以不分页，一次性返回全部，
   * 用于下拉选择器、分类筛选等场景。
   *
   * @returns Promise，返回分类数组 Category[]
   *
   * 请求：GET /api/v1/categories
   */
  listCategories() {
    return api.get('/categories')
  },

  /**
   * 新增商品分类
   *
   * @param data - 分类数据对象
   * @returns Promise
   *
   * 请求：POST /api/v1/categories
   */
  createCategory(data: Category) {
    return api.post('/categories', data)
  },

  /**
   * 更新商品分类
   *
   * @param id - 分类 ID
   * @param data - 更新后的分类数据
   * @returns Promise
   *
   * 请求：PUT /api/v1/categories/:id
   */
  updateCategory(id: number, data: Category) {
    return api.put(`/categories/${id}`, data)
  },

  /**
   * 删除商品分类
   *
   * 注意：如果分类下还存在商品，后端通常会拒绝删除或提示先清空商品。
   *
   * @param id - 分类 ID
   * @returns Promise
   *
   * 请求：DELETE /api/v1/categories/:id
   */
  deleteCategory(id: number) {
    return api.delete(`/categories/${id}`)
  }
}
