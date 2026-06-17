package cn.xuemz.service;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.xuemz.config.LoginProperties;
import cn.xuemz.constants.CacheKeyConstants;
import cn.xuemz.enums.CustomExceptionEnums;
import cn.xuemz.exception.BusinessException;
import cn.xuemz.pojo.vo.CaptchaVo;
import cn.xuemz.utils.DataVerifyUtils;
import cn.xuemz.utils.RedisUtil;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.UUID;

/**
 * 验证码服务
 */
@Service
public class CaptchaService {

    private static final int CAPTCHA_WIDTH = 120;
    private static final int CAPTCHA_HEIGHT = 40;
    private static final int CAPTCHA_CODE_COUNT = 4;
    private static final int CAPTCHA_LINE_COUNT = 20;

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private LoginProperties loginProperties;

    /**
     * 生成验证码
     */
    public CaptchaVo createCaptcha() {
        LineCaptcha captcha = CaptchaUtil.createLineCaptcha(
                CAPTCHA_WIDTH, CAPTCHA_HEIGHT, CAPTCHA_CODE_COUNT, CAPTCHA_LINE_COUNT);
        String captchaKey = UUID.randomUUID().toString().replace("-", "");
        String cacheKey = CacheKeyConstants.CAPTCHA_KEY + captchaKey;
        redisUtil.set(cacheKey, captcha.getCode().toLowerCase(), loginProperties.getCaptchaExpireSeconds());

        CaptchaVo captchaVo = new CaptchaVo();
        captchaVo.setCaptchaKey(captchaKey);
        captchaVo.setCaptchaImage(captcha.getImageBase64Data());
        return captchaVo;
    }

    /**
     * 校验并消费验证码（一次性）
     */
    public void validateAndConsume(String captchaKey, String captchaCode) {
        DataVerifyUtils.objIsBlankError(captchaKey, captchaCode);

        String cacheKey = CacheKeyConstants.CAPTCHA_KEY + captchaKey;
        Object cachedCode = redisUtil.get(cacheKey);
        redisUtil.del(cacheKey);

        if (cachedCode == null) {
            throw new BusinessException(CustomExceptionEnums.CAPTCHA_ERROR);
        }
        if (!cachedCode.toString().equalsIgnoreCase(captchaCode.trim())) {
            throw new BusinessException(CustomExceptionEnums.CAPTCHA_ERROR);
        }
    }

}
