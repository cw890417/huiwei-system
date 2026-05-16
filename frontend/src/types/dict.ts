/**
 * 系统字典类型定义
 * 对应后端 SysDict 实体，用于前端下拉框、单选等组件的选项数据
 */
export interface SysDict {
  /** 主键 ID */
  id?: number
  /** 字典类型（如 delivery_type） */
  dictType: string
  /** 字典标签（显示名称） */
  dictLabel: string
  /** 字典值（存储值） */
  dictValue: string
  /** 排序序号 */
  sortOrder?: number
  /** 状态：1启用 0禁用 */
  status?: number
}
