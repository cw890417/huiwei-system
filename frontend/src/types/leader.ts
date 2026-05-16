/**
 * @fileoverview 团长（Leader）相关的 TypeScript 类型定义
 *
 * 职责：定义团长实体的数据结构接口，为整个前端提供类型约束。
 * 该接口被以下模块使用：
 * - api/leader.ts（API 请求参数和返回值类型）
 * - stores/leader.ts（状态管理的数据类型）
 * - 各视图组件（表单数据绑定、列表渲染等）
 *
 * 所有字段与后端数据库字段一一对应，保证前后端数据结构一致。
 */

/**
 * 团长信息接口
 *
 * 代表一个社区团购团长/合伙人的基本信息：
 * - 个人身份：姓名、微信名、微信 ID、手机号
 * - 收货地址：完整地址字符串 + 省市区三级拆分 + 经纬度坐标
 * - 配送配置：配送方式（送货上门/自提等）、快递费
 *
 * 注意：id 字段标记为可选（?），因为新增团长时 id 由后端自动生成，
 * 前端提交的创建请求不需要包含 id。
 */
export interface Leader {
  /** 团长 ID（主键），新增时由后端自动生成，编辑时必须携带 */
  id?: number
  /** 团长真实姓名 */
  name: string
  /** 团长微信昵称 */
  wxName: string
  /** 团长微信 ID/账号 */
  wxId: string
  /** 手机号码 */
  phone: string
  /** 完整收货地址（省市区 + 详细地址的组合字符串） */
  address: string
  /** 所在省份 */
  province: string
  /** 所在城市 */
  city: string
  /** 所在区/县 */
  district: string
  /** 配送方式：如 'delivery'（送货上门）、'pickup'（自提） */
  deliveryType: string
  /** 经度坐标（用于地图展示和距离计算） */
  lng: number
  /** 纬度坐标（用于地图展示和距离计算） */
  lat: number
  /** 快递/配送费（元） */
  deliveryFee: number
}
