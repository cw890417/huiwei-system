package com.huiwei.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huiwei.common.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户数据访问层 —— MyBatis-Plus 的 Mapper 接口。
 *
 * <p>继承 {@link BaseMapper}{@code <User>} 后，自动获得以下通用 CRUD 方法：
 * <ul>
 *   <li>{@code insert(User entity)} —— 插入一条记录</li>
 *   <li>{@code deleteById(Serializable id)} —— 根据主键删除</li>
 *   <li>{@code updateById(User entity)} —— 根据主键更新</li>
 *   <li>{@code selectById(Serializable id)} —— 根据主键查询</li>
 *   <li>{@code selectList(Wrapper<User> wrapper)} —— 条件查询列表</li>
 *   <li>{@code selectOne(Wrapper<User> wrapper)} —— 条件查询单条记录</li>
 *   <li>{@code selectPage(Page<User> page, Wrapper<User> wrapper)} —— 分页查询</li>
 * </ul>
 *
 * <p>{@code @Mapper} 注解让 MyBatis 识别此接口并生成代理实现类。
 * 无需编写 XML 映射文件，除非有复杂的自定义 SQL。
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
