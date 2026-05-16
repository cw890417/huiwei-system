/**
 * @fileoverview 用户相关类型定义
 *
 * 用途：定义用户实体和保存请求的 TypeScript 接口。
 */

/** 用户 */
export interface User {
  id?: number
  /** 登录用户名 */
  username: string
  /** 真实姓名 */
  realName?: string
  /** 角色标识 */
  role: string
  /** 所属租户 ID（平台管理员可为 null） */
  tenantId?: number | null
  /** 角色 ID（关联 roles 表） */
  roleId?: number
  /** 到期时间（ISO 字符串） */
  expiredAt?: string
  /** 状态：1=启用, 0=禁用 */
  status: number
  /** 创建时间 */
  createdAt?: string
  /** 更新时间 */
  updatedAt?: string
}

/** 用户保存请求 */
export interface UserSaveRequest {
  /** 登录用户名 */
  username: string
  /** 密码（创建时必填，编辑时选填） */
  password?: string
  /** 真实姓名 */
  realName: string
  /** 角色标识 */
  role: string
  /** 所属租户 ID */
  tenantId?: number | null
  /** 角色 ID */
  roleId?: number
  /** 状态：1=启用, 0=禁用 */
  status?: number
  /** 到期时间（ISO 字符串） */
  expiredAt?: string
}
