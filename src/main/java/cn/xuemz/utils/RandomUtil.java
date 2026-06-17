package cn.xuemz.utils;

import java.util.concurrent.ThreadLocalRandom;

/**
 * 随机数工具类
 *
 * @author xue_mz
 */
public class RandomUtil {

    private static final char[] ENGLISH_AND_NUMBER_CHARS =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".toCharArray();

    private RandomUtil() {
    }

    /**
     * 获取指定长度的随机字符串(英文和数字)
     *
     * @param length 长度
     * @return 随机字符串(英文和数字)
     */
    public static String getRandomEnglishAndNumber(int length) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; ++i) {
            sb.append(ENGLISH_AND_NUMBER_CHARS[random.nextInt(ENGLISH_AND_NUMBER_CHARS.length)]);
        }
        return sb.toString();
    }

    /**
     * 获取指定长度的随机字符串(数字)
     *
     * @param length 长度
     * @return 随机字符串(数字)
     */
    public static String getRandomNumber(int length) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; ++i) {
            sb.append((char) ('0' + random.nextInt(10)));
        }
        return sb.toString();
    }

}
