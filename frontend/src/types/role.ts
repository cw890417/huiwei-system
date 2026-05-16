/**
 * @fileoverview 角色与权限相关类型定义
 *
 * 用途：定义角色实体、角色权限明细、角色保存请求的 TypeScript 接口。
 */

/** 角色 */
export interface Role {
  id?: number
  /** 所属租户 ID */
  tenantId?: number
  /** 角色名称 */
  name: string
  /** 角色描述 */
  description?: string
  /** 创建时间 */
  createdAt?: string
  /** 更新时间 */
  updatedAt?: string
}

/** 角色权限明细 */
export interface RolePermission {
  id?: number
  /** 所属角色 ID */
  roleId: number
  /** 模块标识 */
  module: string
  /** 权限级别：r=只读, rw=读写 */
  permLevel: 'r' | 'rw'
}

/** 角色保存请求 */
export interface RoleSaveRequest {
  /** 角色名称 */
  name: string
  /** 角色描述 */
  description?: string
  /** 权限列表，格式为 ["module:level", ...] 如 ["dashboard:rw", "inventory:r"] */
  permissions: string[]
}
