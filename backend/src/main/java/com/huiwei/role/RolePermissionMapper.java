package com.huiwei.role;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色权限 Mapper 接口 —— 继承 MyBatis-Plus 的 BaseMapper，提供基础 CRUD 操作。
 */
@Mapper
public interface RolePermissionMapper extends BaseMapper<RolePermission> {}
