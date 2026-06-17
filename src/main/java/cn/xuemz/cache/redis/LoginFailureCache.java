package cn.xuemz.cache.redis;

import cn.xuemz.config.LoginProperties;
import cn.xuemz.constants.CacheKeyConstants;
import cn.xuemz.enums.CustomExceptionEnums;
import cn.xuemz.exception.BusinessException;
import cn.xuemz.utils.RedisUtil;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * 登录失败次数与账号锁定缓存
 */
@Component
public class LoginFailureCache {

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private LoginProperties loginProperties;

    /**
     * 校验账号是否处于锁定状态
     */
    public void checkAccountLocked(String account) {
        String lockKey = buildLockKey(account);
        if (!redisUtil.hasKey(lockKey)) {
            return;
        }
        long remainingSeconds = redisUtil.getExpire(lockKey);
        String message = CustomExceptionEnums.ACCOUNT_LOCKED.getMsg();
        if (remainingSeconds > 0) {
            message = message + "，请" + formatRemaining(remainingSeconds) + "后重试";
        }
        throw new BusinessException(CustomExceptionEnums.ACCOUNT_LOCKED.getCode(), message);
    }

    /**
     * 记录一次登录失败，达到阈值后锁定账号
     */
    public void recordLoginFailure(String account) {
        String countKey = buildCountKey(account);
        long count = redisUtil.increment(countKey);
        if (count == 1) {
            redisUtil.expire(countKey, loginProperties.getFailCountWindowSeconds());
        }
        if (count >= loginProperties.getMaxFailCount()) {
            redisUtil.set(buildLockKey(account), "1", loginProperties.getLockDurationSeconds());
            redisUtil.del(countKey);
        }
    }

    /**
     * 登录成功后清除失败记录
     */
    public void clearLoginFailures(String account) {
        redisUtil.del(buildCountKey(account));
        redisUtil.del(buildLockKey(account));
    }

    private String buildCountKey(String account) {
        return CacheKeyConstants.LOGIN_FAIL_COUNT_KEY + account;
    }

    private String buildLockKey(String account) {
        return CacheKeyConstants.LOGIN_LOCK_KEY + account;
    }

    private String formatRemaining(long seconds) {
        if (seconds >= 60) {
            long minutes = (seconds + 59) / 60;
            return minutes + "分钟";
        }
        return seconds + "秒";
    }

}
