/**
 * 团长管理模块。
 * <p>
 * 本模块负责社区团长信息的 CRUD（增删改查），以及 Excel 批量导入/导出功能。
 * 团长是社区团购场景中的核心角色，负责社区内的订单分发与客户关系维护。
 * </p>
 *
 * <ul>
 *   <li>{@link com.huiwei.leader.Leader} — 团长实体，映射到 leaders 表</li>
 *   <li>{@link com.huiwei.leader.LeaderController} — REST API 控制器</li>
 *   <li>{@link com.huiwei.leader.LeaderService} — 业务逻辑层，包含 CRUD 和 Excel 处理</li>
 *   <li>{@link com.huiwei.leader.LeaderMapper} — MyBatis-Plus 数据访问层</li>
 * </ul>
 */
@org.springframework.modulith.ApplicationModule(displayName = "团长管理")
package com.huiwei.leader;
