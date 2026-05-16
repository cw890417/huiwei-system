/**
 * 商品管理模块。
 * <p>
 * 本模块负责商品的 CRUD（增删改查）及 Excel 批量导入，同时管理商品分类。
 * 每个商品关联一个分类，包含编码、规格、单位、价格、换算系数等业务字段。
 * </p>
 *
 * <ul>
 *   <li>{@link com.huiwei.product.Product} — 商品实体，映射到 products 表</li>
 *   <li>{@link com.huiwei.product.Category} — 分类实体，映射到 categories 表</li>
 *   <li>{@link com.huiwei.product.ProductController} — REST API 控制器</li>
 *   <li>{@link com.huiwei.product.ProductService} — 业务逻辑层，包含商品和分类的 CRUD 及 Excel 导入</li>
 *   <li>{@link com.huiwei.product.ProductMapper} — 商品 MyBatis-Plus 数据访问层</li>
 *   <li>{@link com.huiwei.product.CategoryMapper} — 分类 MyBatis-Plus 数据访问层</li>
 * </ul>
 */
@org.springframework.modulith.ApplicationModule(displayName = "商品管理")
package com.huiwei.product;
