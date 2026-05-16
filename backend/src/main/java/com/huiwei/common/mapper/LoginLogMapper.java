package com.huiwei.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huiwei.common.entity.LoginLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 登录日志 Mapper 接口 —— 继承 MyBatis-Plus 的 BaseMapper，提供基础 CRUD 操作。
 */
@Mapper
public interface LoginLogMapper extends BaseMapper<LoginLog> {}
