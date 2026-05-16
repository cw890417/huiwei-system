package com.huiwei.product;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品分类数据访问层接口。
 * <p>
 * 继承 MyBatis-Plus 的 {@link BaseMapper}，自动获得通用 CRUD 方法。
 * 配合 {@link LambdaQueryWrapper} 可灵活构建查询条件。
 * </p>
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}
