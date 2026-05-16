/**
 * 系统字典 API 模块
 * 封装字典（码值）相关的 HTTP 请求，供前端下拉框组件和管理页面使用
 */
import api from './index'
import type { SysDict } from '@/types/dict'

export const dictApi = {
  /** 按类型查询启用的字典项（供下拉框等组件使用） */
  listByType(type: string) {
    return api.get('/dict/list', { params: { type } }) as Promise<SysDict[]>
  },

  /** 查询所有字典项（管理页面用） */
  listAll() {
    return api.get('/dict') as Promise<SysDict[]>
  },

  /** 新增字典项 */
  create(data: Partial<SysDict>) {
    return api.post('/dict', data)
  },

  /** 更新字典项 */
  update(id: number, data: Partial<SysDict>) {
    return api.put(`/dict/${id}`, data)
  },

  /** 删除单个字典项 */
  delete(id: number) {
    return api.delete(`/dict/${id}`)
  },

  /** 批量删除字典项 */
  batchDelete(ids: number[]) {
    return api.delete('/dict/batch', { data: { ids } })
  },

  /** Excel 导入 */
  importExcel(file: File) {
    const form = new FormData()
    form.append('file', file)
    return api.post('/dict/import', form, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  /**
   * Excel 导出并触发浏览器下载
   * 与 LeaderView 的导出模式一致：接收 blob，生成临时 URL 触发下载
   */
  async exportExcel() {
    const response = await api.get('/dict/export', { responseType: 'blob' })
    const url = window.URL.createObjectURL(response as unknown as Blob)
    const a = document.createElement('a')
    a.href = url
    a.download = '码值信息.xlsx'
    a.click()
    window.URL.revokeObjectURL(url)
  }
}
