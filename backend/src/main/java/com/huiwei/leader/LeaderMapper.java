package com.huiwei.leader;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 团长数据访问层接口。
 * <p>
 * 继承 MyBatis-Plus 的 {@link BaseMapper}，自动获得通用 CRUD 方法（insert、selectById、selectList、updateById、deleteById 等），
 * 无需编写 XML 映射文件即可完成基础数据库操作。
 * {@link Mapper} 注解将其注册为 Spring Bean，并支持 MyBatis 自动扫描。
 * </p>
 */
@Mapper
public interface LeaderMapper extends BaseMapper<Leader> {
}
