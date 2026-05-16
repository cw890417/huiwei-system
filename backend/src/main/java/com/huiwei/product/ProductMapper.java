package com.huiwei.product;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品数据访问层接口。
 * <p>
 * 继承 MyBatis-Plus 的 {@link BaseMapper}，自动获得通用 CRUD 方法。
 * 配合 {@link LambdaQueryWrapper} 可灵活按商品名称、分类等条件查询。
 * </p>
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}
