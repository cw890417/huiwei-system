/**
 * @fileoverview 菜单 API 模块
 *
 * 职责：封装菜单相关的 HTTP 请求，包括全量菜单树和用户可见菜单树的查询。
 */

import api from './index'
import type { MenuNode } from '@/types/menu'

export const menuApi = {
  /**
   * 获取全量菜单树（角色配置页使用）
   * @returns Promise，解包后返回 MenuNode[]
   */
  list(): Promise<MenuNode[]> {
    return api.get('/menus') as any
  },

  /**
   * 获取当前用户可见的菜单树（侧边栏使用）
   * @returns Promise，解包后返回 MenuNode[]
   */
  userMenus(): Promise<MenuNode[]> {
    return api.get('/menus/user') as any
  }
}
