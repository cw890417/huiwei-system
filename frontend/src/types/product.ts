/**
 * @fileoverview 商品（Product）与商品分类（Category）相关的 TypeScript 类型定义
 *
 * 职责：定义商品和商品分类两个实体接口，约束相关数据的结构。
 * 被以下模块使用：
 * - api/product.ts（请求参数与返回值类型）
 * - stores/product.ts（状态管理的数据类型）
 * - 商品管理相关视图组件
 */

/**
 * 商品信息接口
 *
 * 代表系统中的一个商品/SKU：
 * - 基本信息：编码、名称、规格、单位
 * - 分类归属：分类 ID（可为 null 表示未分类）
 * - 计量相关：换算系数（箱/个的换算）、体积系数
 * - 价格相关：成本价、售价
 * - 状态：上架/下架等
 */
export interface Product {
  /** 商品 ID，新增时后端自动生成 */
  id?: number
  /** 商品编码（唯一标识，如 SKU-001） */
  code: string
  /** 商品名称 */
  name: string
  /** 规格描述（如 "500ml/瓶"、"10kg/袋"） */
  spec: string
  /** 所属分类 ID，可为 null 表示未分类 */
  categoryId: number | null
  /** 分类名称（后端关联查询填充） */
  categoryName?: string
  /** 计量单位（如 "瓶"、"袋"、"箱"） */
  unit: string
  /** 换算系数：表示 1 箱 = 多少基本单位（用于采购与零售单位的转换） */
  convertFactor: number
  /** 体积系数：用于计算商品占用的仓储/运输空间 */
  volumeFactor: number
  /** 成本价格（元），采购进货价格 */
  costPrice: number
  /** 销售价格（元），卖给客户的价格 */
  price: number
  /** 商品状态：0-下架, 1-上架 */
  status: number
}

/**
 * 商品分类接口
 *
 * 用于对商品进行分组管理，如"生鲜"、"日用"、"零食"等。
 * 分类数据量通常较小，适合全量加载后用于下拉筛选。
 */
export interface Category {
  /** 分类 ID，新增时后端自动生成 */
  id?: number
  /** 分类名称（如 "生鲜"、"日用品"） */
  name: string
  /** 排序序号，数值越小越靠前，用于控制分类在列表中的显示顺序 */
  sortOrder: number
}
