package com.huiwei.menu;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 菜单实体 —— 映射到数据库 menus 表。
 *
 * <p>支持最多3级级联菜单，通过 parentId 自引用构建树形结构。
 * children 字段为内存字段，不映射到数据库，用于返回菜单树。
 */
@Data
@TableName("menus")
public class Menu {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 父菜单ID，NULL=顶级 */
    private Long parentId;
    /** 菜单名称 */
    private String name;
    /** 前端路由路径 */
    private String path;
    /** Element Plus 图标名 */
    private String icon;
    /** 绑定的权限模块标识，NULL=纯分组节点 */
    private String module;
    /** 排序号，越小越靠前 */
    private Integer sortOrder;
    /** 是否显示：1=显示 0=隐藏 */
    private Integer visible;
    /** 创建时间 */
    private LocalDateTime createdAt;
    /** 更新时间 */
    private LocalDateTime updatedAt;

    /** 子菜单列表（内存字段，不映射数据库） */
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private List<Menu> children = new ArrayList<>();
}
