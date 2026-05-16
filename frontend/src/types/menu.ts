/**
 * @fileoverview 菜单相关 TypeScript 类型定义
 */

/** 菜单节点，支持递归 children */
export interface MenuNode {
  id: number
  parentId?: number | null
  name: string
  path?: string
  icon?: string
  module?: string | null
  sortOrder: number
  visible: number
  /** 子菜单列表 */
  children: MenuNode[]
}
