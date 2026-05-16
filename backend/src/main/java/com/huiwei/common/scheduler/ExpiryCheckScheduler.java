package com.huiwei.common.scheduler;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.huiwei.common.entity.User;
import com.huiwei.common.mapper.UserMapper;
import com.huiwei.tenant.Tenant;
import com.huiwei.tenant.TenantMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 到期检查定时任务 —— 每日凌晨 2 点自动扫描并禁用已到期的公司和用户。
 *
 * <p>执行逻辑：
 * <ol>
 *   <li>扫描租户表：将 {@code expiredAt < now} 且 {@code status=1} 的公司状态设为 0（禁用）</li>
 *   <li>扫描用户表：将 {@code expiredAt < now} 且 {@code status=1} 的用户状态设为 0（禁用）</li>
 * </ol>
 *
 * <p>注意：{@code expiredAt} 为 NULL 的记录表示永不过期，不会被禁用。
 *
 * <p>通过 {@link EnableScheduling} 启用 Spring 定时任务支持，
 * 使用 Cron 表达式 {@code "0 0 2 * * ?"} 在每日凌晨 2:00 执行。
 */
@Component
@EnableScheduling
public class ExpiryCheckScheduler {

    private static final Logger log = LoggerFactory.getLogger(ExpiryCheckScheduler.class);

    private final TenantMapper tenantMapper;
    private final UserMapper userMapper;

    public ExpiryCheckScheduler(TenantMapper tenantMapper, UserMapper userMapper) {
        this.tenantMapper = tenantMapper;
        this.userMapper = userMapper;
    }

    /**
     * 每日凌晨 2 点执行到期检查。
     *
     * <p>使用 MyBatis-Plus 的 {@link LambdaUpdateWrapper} 进行批量条件更新，
     * 避免逐条查询再更新造成的性能开销。
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void checkExpired() {
        LocalDateTime now = LocalDateTime.now();
        log.info("到期检查任务开始...");

        // 禁用已到期的公司
        int tenantCount = tenantMapper.update(null,
                new LambdaUpdateWrapper<Tenant>()
                        .lt(Tenant::getExpiredAt, now)
                        .eq(Tenant::getStatus, 1)
                        .set(Tenant::getStatus, 0));
        if (tenantCount > 0) {
            log.info("已禁用 {} 个到期公司", tenantCount);
        }

        // 禁用已到期的用户
        int userCount = userMapper.update(null,
                new LambdaUpdateWrapper<User>()
                        .lt(User::getExpiredAt, now)
                        .eq(User::getStatus, 1)
                        .set(User::getStatus, 0));
        if (userCount > 0) {
            log.info("已禁用 {} 个到期用户", userCount);
        }

        log.info("到期检查任务完成");
    }
}
