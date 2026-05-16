package com.huiwei.dict;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统字典数据访问层接口。
 * <p>
 * 继承 MyBatis-Plus 的 {@link BaseMapper}，自动获得通用 CRUD 方法。
 * 按类型筛选等操作通过 Service 层的 {@link com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper} 实现。
 * </p>
 */
@Mapper
public interface SysDictMapper extends BaseMapper<SysDict> {
}
