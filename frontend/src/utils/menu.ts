/**
 * @fileoverview 菜单树工具函数
 *
 * 提供在菜单树中按路径查找节点的功能，用于面包屑导航和标签标题生成。
 */

import type { MenuNode } from '@/types/menu'

/** 面包屑节点：菜单名 + 可选路由路径 */
export interface BreadcrumbItem {
  name: string
  path?: string
}

/**
 * 在菜单树中递归查找匹配 path 的节点，返回从根到目标的面包屑链。
 * 如果找不到匹配节点，返回空数组。
 *
 * @param tree - 菜单树
 * @param targetPath - 要查找的路由路径
 * @returns 面包屑节点数组（祖先 → 目标）
 */
export function findBreadcrumb(tree: MenuNode[], targetPath: string): BreadcrumbItem[] {
  for (const node of tree) {
    if (node.path === targetPath) {
      return [{ name: node.name, path: node.path }]
    }
    if (node.children && node.children.length > 0) {
      const childResult = findBreadcrumb(node.children, targetPath)
      if (childResult.length > 0) {
        // 如果父节点有 path（可点击），加入面包屑
        if (node.path) {
          return [{ name: node.name, path: node.path }, ...childResult]
        }
        // 如果父节点无 path（纯分组），只加 name 不设链接
        return [{ name: node.name }, ...childResult]
      }
    }
  }
  return []
}
