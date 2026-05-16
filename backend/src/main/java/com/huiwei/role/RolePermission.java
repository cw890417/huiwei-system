package com.huiwei.role;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 角色权限实体类 —— 映射到数据库 {@code role_permissions} 表。
 *
 * <p>定义每个角色在各模块上的权限级别：
 * <ul>
 *   <li>{@code r} —— 只读权限</li>
 *   <li>{@code rw} —— 读写权限</li>
 * </ul>
 */
@Data
@TableName("role_permissions")
public class RolePermission {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 关联的角色ID */
    private Long roleId;
    /** 模块名称（如 dashboard、products、leaders 等） */
    private String module;
    /** 权限级别：r=只读，rw=读写 */
    private String permLevel;
}
