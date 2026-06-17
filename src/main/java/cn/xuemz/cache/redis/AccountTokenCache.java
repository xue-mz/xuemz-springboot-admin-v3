package cn.xuemz.cache.redis;

import cn.xuemz.constants.CacheKeyConstants;
import cn.xuemz.security.JwtProperties;
import cn.xuemz.utils.DataVerifyUtils;
import cn.xuemz.utils.RedisUtil;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 账号 token 缓存类，redis key 为 account，值为 token 集合
 *
 * @author xue_mz
 * date 2026/6/11 12:15
 */

@Component
public class AccountTokenCache {

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private JwtProperties jwtProperties;


    /**
     * 根据账号获取全部 token
     *
     * @param account 账号
     * @return token 集合，缓存不存在时返回空集合
     */
    public Set<String> getTokens(String account) {
        DataVerifyUtils.objIsBlankError(account);
        return redisUtil.sMembers(buildKey(account)).stream()
                .map(String::valueOf)
                .collect(Collectors.toSet());
    }

    /**
     * 缓存账号 token
     *
     * @param account 账号
     * @param token   token
     */
    public void addToken(String account, String token) {
        DataVerifyUtils.objIsBlankError(account, token);
        redisUtil.sAdd(buildKey(account), token, jwtProperties.getExpirationSeconds());
    }

    /**
     * 删除账号下指定 token
     *
     * @param account 账号
     * @param token   token
     */
    public void deleteToken(String account, String token) {
        DataVerifyUtils.objIsBlankError(account, token);
        String key = buildKey(account);
        redisUtil.sRem(key, token);
        if (!redisUtil.hasSetKey(key)) {
            redisUtil.del(key);
        }
    }

    /**
     * 删除账号下全部 token
     *
     * @param account 账号
     */
    public void deleteAllTokens(String account) {
        DataVerifyUtils.objIsBlankError(account);
        redisUtil.del(buildKey(account));
    }

    private String buildKey(String account) {
        return CacheKeyConstants.ACCOUNT_TOKEN_KEY + account;
    }

}
