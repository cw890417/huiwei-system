package com.huiwei.common.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * MyBatis-Plus 字段自动填充处理器 —— 在插入和更新时自动设置时间戳。
 *
 * <p>配合实体类中的 {@code @TableField(fill = FieldFill.INSERT)} 和
 * {@code @TableField(fill = FieldFill.INSERT_UPDATE)} 使用。
 * 当实体对象有标记了自动填充的字段时，本处理器会自动为其赋值，
 * 避免每次插入/更新时手动设置 {@code createdAt} 和 {@code updatedAt}。
 *
 * <p>自动填充场景：
 * <ul>
 *   <li><b>插入</b>（INSERT）：自动填充 {@code createdAt} 和 {@code updatedAt} 为当前时间</li>
 *   <li><b>更新</b>（UPDATE）：自动填充 {@code updatedAt} 为当前时间</li>
 * </ul>
 */
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    /**
     * 插入数据时自动填充。
     *
     * <p>使用 {@code strictInsertFill} 方法，仅在目标字段值为 null 时才填充，
     * 不会覆盖业务代码显式设置的值。
     *
     * @param metaObject MyBatis 元对象，包含正在插入的实体信息
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        // 插入时自动设置创建时间
        this.strictInsertFill(metaObject, "createdAt", LocalDateTime.class, LocalDateTime.now());
        // 插入时自动设置更新时间
        this.strictInsertFill(metaObject, "updatedAt", LocalDateTime.class, LocalDateTime.now());
    }

    /**
     * 更新数据时自动填充。
     *
     * <p>使用 {@code strictUpdateFill} 方法，仅在目标字段值为 null 时才填充。
     *
     * @param metaObject MyBatis 元对象，包含正在更新的实体信息
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        // 更新时自动设置更新时间
        this.strictUpdateFill(metaObject, "updatedAt", LocalDateTime.class, LocalDateTime.now());
    }
}
