package cn.xuemz.cache.redis;

import cn.xuemz.constants.CacheKeyConstants;
import cn.xuemz.enums.CustomExceptionEnums;
import cn.xuemz.exception.BusinessException;
import cn.xuemz.pojo.entity.SysUserDo;
import cn.xuemz.security.JwtProperties;
import cn.xuemz.utils.DataVerifyUtils;
import cn.xuemz.utils.RedisUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.Map;

/**
 * 系统用户token缓存类
 */
@Component
public class SysUserTokenCache {

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private ObjectMapper objectMapper;

    @Resource
    private JwtProperties jwtProperties;

    public SysUserDo getUserInfoByToken(String token) {

        DataVerifyUtils.objIsBlankError(CustomExceptionEnums.INVALID_TOKEN, token);

        try {
            Object cached = redisUtil.get(CacheKeyConstants.USER_TOKEN_KEY + token);
            SysUserDo sysUserDo = toSysUserDo(cached);
            DataVerifyUtils.objIsBlankError(CustomExceptionEnums.INVALID_TOKEN, sysUserDo);
            return sysUserDo;
        } catch (Exception e) {
            throw new BusinessException(CustomExceptionEnums.INVALID_TOKEN);
        }

    }

    public void deleteToken(String token) {
        DataVerifyUtils.objIsBlankError(CustomExceptionEnums.INVALID_TOKEN, token);
        redisUtil.del(CacheKeyConstants.USER_TOKEN_KEY + token);
    }

    public void addToken(String token, SysUserDo sysUserDo) {
        DataVerifyUtils.objIsBlankError(CustomExceptionEnums.INVALID_TOKEN, token, sysUserDo);
        SysUserDo cacheUser = new SysUserDo();
        BeanUtils.copyProperties(sysUserDo, cacheUser);
        cacheUser.setPassword(null);
        redisUtil.set(CacheKeyConstants.USER_TOKEN_KEY + token, cacheUser, jwtProperties.getExpirationSeconds());
    }

    private SysUserDo toSysUserDo(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof SysUserDo) {
            return (SysUserDo) value;
        }
        if (value instanceof Map) {
            return objectMapper.convertValue(value, SysUserDo.class);
        }
        return null;
    }

}
