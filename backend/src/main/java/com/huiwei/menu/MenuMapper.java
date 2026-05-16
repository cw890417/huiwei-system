package com.huiwei.menu;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 菜单 Mapper 接口 —— 继承 MyBatis-Plus 的 BaseMapper，提供基础 CRUD。
 */
@Mapper
public interface MenuMapper extends BaseMapper<Menu> {}
