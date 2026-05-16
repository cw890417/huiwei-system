/**
 * @fileoverview 租户（公司）相关类型定义
 *
 * 用途：定义租户实体的 TypeScript 接口，供 API 调用和组件使用。
 */

/** 租户/公司 */
export interface Tenant {
  id?: number
  /** 公司名称 */
  name: string
  /** 联系人姓名 */
  contactName?: string
  /** 联系电话 */
  contactPhone?: string
  /** 到期时间（ISO 字符串） */
  expiredAt?: string
  /** 状态：1=启用, 0=禁用 */
  status: number
  /** 创建时间 */
  createdAt?: string
  /** 更新时间 */
  updatedAt?: string
}
