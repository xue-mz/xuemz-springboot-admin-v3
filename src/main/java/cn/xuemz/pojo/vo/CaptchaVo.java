package cn.xuemz.pojo.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 验证码响应
 */
@Data
public class CaptchaVo implements Serializable {

    /**
     * 验证码唯一标识
     */
    private String captchaKey;

    /**
     * 验证码图片（Base64 Data URI）
     */
    private String captchaImage;

}
