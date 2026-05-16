package com.huiwei.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 登录日志实体类 —— 映射到数据库 {@code login_logs} 表。
 *
 * <p>记录每次登录尝试的结果，用于安全审计和异常登录检测。
 * <ul>
 *   <li>{@code id} —— 主键，自增</li>
 *   <li>{@code userId} —— 用户ID（登录失败时可能为NULL）</li>
 *   <li>{@code username} —— 登录用户名</li>
 *   <li>{@code ip} —— 客户端IP地址</li>
 *   <li>{@code result} —— 登录结果：success/failed/disabled/expired</li>
 *   <li>{@code message} —— 附加信息（如失败原因）</li>
 *   <li>{@code createdAt} —— 创建时间，自动填充</li>
 * </ul>
 */
@Data
@TableName("login_logs")
public class LoginLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 用户ID，登录失败时可能为NULL */
    private Long userId;
    /** 登录用户名 */
    private String username;
    /** 客户端IP地址 */
    private String ip;
    /** 登录结果：success/failed/disabled/expired */
    private String result;
    /** 附加信息 */
    private String message;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
