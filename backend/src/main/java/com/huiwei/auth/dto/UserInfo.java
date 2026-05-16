package com.huiwei.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 用户信息 DTO —— 登录成功后返回给客户端的用户基本信息。
 *
 * <p>包含用户身份、角色和所属公司等关键信息，前端用于：
 * <ul>
 *   <li>显示当前登录用户名和真实姓名</li>
 *   <li>根据角色控制界面显示（如管理员菜单）</li>
 *   <li>根据 tenantId 进行数据隔离</li>
 * </ul>
 */
@Data
@AllArgsConstructor
public class UserInfo {
    /** 用户主键ID */
    private Long userId;
    /** 登录用户名 */
    private String username;
    /** 用户真实姓名 */
    private String realName;
    /** 角色标识（如 admin、operator、viewer） */
    private String role;
    /** 所属公司ID，平台管理员为NULL */
    private Long tenantId;
    /** 角色ID */
    private Long roleId;
}
