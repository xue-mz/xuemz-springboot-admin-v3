package cn.xuemz.pojo.vo;

import lombok.Data;

/**
 * @author xue_mz
 * date 2024/4/8 14:58
 */
@Data
public class IterateSysMenuVo {

    /**
     * 是否显示（1-是，0-否）
     */
    private Boolean hidden;

    /**
     * 是否嵌套（1-是，0-否）
     */
    private Boolean alwaysShow;

    /**
     * 路由标题
     */
    private String title;

    /**
     * 路由图标
     */
    private String icon;

    /**
     * 是否固定在tag中（1-是，0-否）
     */
    private Boolean affix;

    /**
     * 是否显示在tag中（1-是，0-否）
     */
    private Boolean noTagsView;

    /**
     * 是否缓存（1-是，0-否）
     */
    private Boolean keepAlive;

    /**
     * 是否外链（1-是，0-否）
     */
    private Boolean isLink;

    /**
     * i18nKey
     */
    private String i18nKey;

}
