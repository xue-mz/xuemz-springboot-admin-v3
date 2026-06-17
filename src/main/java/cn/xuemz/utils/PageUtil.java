package cn.xuemz.utils;


import cn.xuemz.constants.Constants;
import lombok.Data;

/**
 * 分页工具类
 *
 * @author xmz
 */
@Data
public class PageUtil {

    /**
     * 默认当前页码
     */
    public static final int DEFAULT_PAGE_NO = 1;

    /**
     * 默认分页大小
     */
    public static final int DEFAULT_PAGE_SIZE = 10;

    /**
     * 当前页码
     */
    private Integer pageNo;

    /**
     * 分页大小
     */
    private Integer pageSize;

    /**
     * 获取规范化后的当前页码（null 或小于 1 时使用默认值 1）
     */
    public long getPageNo() {
        return normalizePageNo(pageNo);
    }

    /**
     * 获取规范化后的分页大小（null 或小于 1 时使用默认值 10，上限 {@link Constants#PAGE_MAX_SIZE}）
     */
    public long getPageSize() {
        return normalizePageSize(pageSize);
    }

    public static long normalizePageNo(Integer pageNo) {
        if (pageNo == null || pageNo < DEFAULT_PAGE_NO) {
            return DEFAULT_PAGE_NO;
        }
        return pageNo;
    }

    public static long normalizePageSize(Integer pageSize) {
        if (pageSize == null || pageSize < 1) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(pageSize.longValue(), Constants.PAGE_MAX_SIZE);
    }

}
