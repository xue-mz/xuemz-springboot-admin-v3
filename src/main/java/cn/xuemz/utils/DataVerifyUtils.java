package cn.xuemz.utils;


import cn.xuemz.enums.CustomExceptionEnums;
import cn.xuemz.exception.BusinessException;

import java.util.Collection;
import java.util.Map;

/**
 * 用于数据校验的工具类
 *
 * @author xue_mz
 */
public class DataVerifyUtils {

    /**
     * 数据是否为空，为空则抛出无效参数异常
     *
     * @param objects 值
     */
    public static void objIsBlankError(Object... objects) {
        objIsBlankError(CustomExceptionEnums.INVALID_ARGUMENTS_0003, objects);
    }

    /**
     * 数据是否为空，为空则抛出传入的异常枚举
     *
     * @param customExceptionEnums 异常枚举
     * @param objects              一个或多个值
     */
    public static void objIsBlankError(CustomExceptionEnums customExceptionEnums, Object... objects) {
        if (objects == null) {
            throw new BusinessException(customExceptionEnums);
        }
        for (Object object : objects) {
            if (objIsBlank(object)) {
                throw new BusinessException(customExceptionEnums);
            }
        }
    }

    /**
     * 判断数据是否为空，返回boolean值
     *
     * @param object 数据
     * @return 是否为空
     */
    public static boolean objIsBlank(Object object) {
        return isBlank(object);
    }

    /**
     * 判断数据集是否都为空，返回boolean值
     *
     * @param objects 数据集
     * @return 是否为空
     */
    public static boolean objsIsBlank(Object... objects) {
        if (objects == null) {
            return true;
        }
        for (Object object : objects) {
            if (!objIsBlank(object)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断数据是否非空
     *
     * @param object 数据
     * @return 是否非空
     */
    public static boolean objIsNotBlank(Object object) {
        return !objIsBlank(object);
    }

    /**
     * 判断数据集是否都非空
     *
     * @param objects 数据集
     * @return 是否非空
     */
    public static boolean objsIsNotBlank(Object... objects) {
        if (objects == null) {
            return false;
        }
        for (Object object : objects) {
            if (objIsBlank(object)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isBlank(Object object) {
        if (object == null) {
            return true;
        }
        if (object instanceof CharSequence) {
            CharSequence cs = (CharSequence) object;
            if (charSequenceIsBlank(cs)) {
                return true;
            }
            String str = cs.toString();
            return "null".contentEquals(str) || "Null".contentEquals(str);
        }
        if (object instanceof Character) {
            return object.equals(' ');
        }
        if (object instanceof Collection) {
            return ((Collection<?>) object).isEmpty();
        }
        if (object instanceof Map) {
            return ((Map<?, ?>) object).isEmpty();
        }
        if (object instanceof Object[]) {
            return ((Object[]) object).length == 0;
        }
        return false;
    }

    private static boolean charSequenceIsBlank(CharSequence cs) {
        for (int i = 0; i < cs.length(); i++) {
            if (cs.charAt(i) != ' ') {
                return false;
            }
        }
        return true;
    }

}
