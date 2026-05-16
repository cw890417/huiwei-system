/**
 * @fileoverview 商品状态管理 Store（Pinia）
 *
 * 职责：管理商品模块和商品分类模块的所有前端状态，包括：
 * - 商品列表（products）、商品总数（total）、加载状态（loading）
 * - 商品分类列表（categories），用于下拉选择器等场景
 * - 商品和分类的 CRUD 操作、Excel 导入
 *
 * 因为商品和分类在业务上紧密关联（每个商品属于某个分类），
 * 所以将两者的状态放在同一个 Store 中管理。
 */

import { defineStore } from 'pinia'
import { ref } from 'vue'
import { productApi } from '@/api/product'
import type { Product, Category } from '@/types/product'

/**
 * 商品 Store
 *
 * 包含商品数据和分类数据两种状态，以及对应的 CRUD 操作。
 * 使用 Setup Store 语法，通过 return 暴露给组件。
 */
export const useProductStore = defineStore('product', () => {
  /** 商品列表（响应式数组） */
  const products = ref<Product[]>([])
  /** 符合条件的商品总条数（分页组件需要） */
  const total = ref(0)
  /** 是否正在加载商品数据 */
  const loading = ref(false)
  /** 商品分类列表（全量，不分页），常用于下拉筛选 */
  const categories = ref<Category[]>([])

  // ==================== 商品操作 ====================

  /**
   * 获取商品分页列表
   *
   * 使用 try/finally 模式保证 loading 状态在任何情况下都能恢复。
   *
   * @param params - 分页与筛选参数
   */
  async function fetchProducts(params: { page: number; size: number; keyword?: string; categoryId?: number }) {
    loading.value = true
    try {
      const res: any = await productApi.list(params)
      products.value = res.records
      total.value = res.total
    } finally {
      loading.value = false
    }
  }

  /**
   * 保存商品（新增或更新）
   *
   * 通过 data.id 是否存在来区分新增和更新操作。
   *
   * @param data - 商品数据对象
   */
  async function save(data: Product) {
    if (data.id) {
      await productApi.update(data.id, data)
    } else {
      await productApi.create(data)
    }
  }

  /**
   * 删除商品
   *
   * @param id - 商品 ID
   */
  async function remove(id: number) {
    await productApi.delete(id)
  }

  /**
   * 批量删除商品
   *
   * @param ids - 要删除的商品 ID 数组
   */
  async function removeBatch(ids: number[]) {
    await productApi.deleteBatch(ids)
  }

  /**
   * 批量导入商品（Excel 上传）
   *
   * 透传 file 到 API 层，导入成功后调用方需要手动刷新列表。
   *
   * @param file - Excel 文件对象
   * @returns Promise，返回导入结果
   */
  async function importProducts(file: File) {
    return await productApi.importExcel(file)
  }

  /**
   * 导出商品信息为 Excel 并触发浏览器下载
   *
   * 核心流程：
   * 1. 调用 productApi.exportExcel 获取 Excel 的二进制 blob 数据
   * 2. 使用 window.URL.createObjectURL 将 blob 转为临时 URL
   * 3. 创建隐藏的 <a> 标签触发浏览器下载
   * 4. 下载完成后释放 URL 对象内存
   *
   * @param keyword - 可选，按商品名称筛选导出
   * @param categoryId - 可选，按分类 ID 筛选导出
   */
  async function exportProducts(keyword?: string, categoryId?: number) {
    const blob = await productApi.exportExcel({ keyword, categoryId }) as unknown as Blob
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = '商品信息.xlsx'
    a.click()
    window.URL.revokeObjectURL(url)
  }

  // ==================== 分类操作 ====================

  /**
   * 获取所有商品分类
   *
   * 分类数量较少，一次性加载全部，存入 categories 响应式变量。
   * 组件可直接绑定 categories 进行渲染（如下拉选择器）。
   */
  async function fetchCategories() {
    categories.value = await productApi.listCategories() as any
  }

  /**
   * 保存商品分类（新增或更新）
   *
   * @param data - 分类数据对象
   */
  async function saveCategory(data: Category) {
    if (data.id) {
      await productApi.updateCategory(data.id, data)
    } else {
      await productApi.createCategory(data)
    }
  }

  /**
   * 删除商品分类
   *
   * @param id - 分类 ID
   */
  async function removeCategory(id: number) {
    await productApi.deleteCategory(id)
  }

  // 暴露状态和方法
  return { products, total, loading, categories, fetchProducts, save, remove, removeBatch, importProducts, exportProducts, fetchCategories, saveCategory, removeCategory }
})
