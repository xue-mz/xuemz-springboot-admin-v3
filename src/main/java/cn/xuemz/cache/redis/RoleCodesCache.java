package cn.xuemz.cache.redis;

import cn.xuemz.constants.CacheKeyConstants;
import cn.xuemz.enums.CustomExceptionEnums;
import cn.xuemz.security.JwtProperties;
import cn.xuemz.utils.DataVerifyUtils;
import cn.xuemz.utils.RedisUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户角色编码缓存类，redis key 为 account，值为角色编码列表
 *
 * @author xue_mz
 * date 2026/6/10 10:07
 */
@Component
public class RoleCodesCache {

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private ObjectMapper objectMapper;

    @Resource
    private JwtProperties jwtProperties;

    /**
     * 根据账号获取角色编码列表
     *
     * @param account 账号
     * @return 角色编码列表，缓存不存在时返回空列表
     */
    public List<String> getRoleCodes(String account) {
        DataVerifyUtils.objIsBlankError(account);
        Object cached = redisUtil.get(buildKey(account));
        List<String> roleCodes = toRoleCodeList(cached);
        return roleCodes == null ? Collections.emptyList() : roleCodes;
    }

    /**
     * 缓存用户角色编码列表
     *
     * @param account   账号
     * @param roleCodes 角色编码列表
     */
    public void addRoleCodes(String account, List<String> roleCodes) {
        DataVerifyUtils.objIsBlankError(CustomExceptionEnums.ACCESS_DENIED, account, roleCodes);
        redisUtil.set(buildKey(account), roleCodes, jwtProperties.getExpirationSeconds());
    }

    /**
     * 删除用户角色编码缓存
     *
     * @param account 账号
     */
    public void deleteRoleCodes(String account) {
        DataVerifyUtils.objIsBlankError(account);
        redisUtil.del(buildKey(account));
    }

    private String buildKey(String account) {
        return CacheKeyConstants.USER_ROLE_KEY + account;
    }

    private List<String> toRoleCodeList(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof List) {
            List<?> list = (List<?>) value;
            return list.stream().map(String::valueOf).collect(Collectors.toList());
        }
        return objectMapper.convertValue(value, new TypeReference<List<String>>() {
        });
    }

}
