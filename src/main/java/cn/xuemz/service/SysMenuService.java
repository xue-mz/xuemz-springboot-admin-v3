package cn.xuemz.service;

import cn.xuemz.constants.Constants;
import cn.xuemz.enums.CustomExceptionEnums;
import cn.xuemz.exception.BusinessException;
import cn.xuemz.pojo.vo.IterateSysMenuVo;
import cn.xuemz.security.SecurityUtils;
import cn.xuemz.utils.DataVerifyUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.xuemz.mapper.SysMenuMapper;
import org.springframework.stereotype.Service;
import cn.xuemz.pojo.entity.SysMenuDo;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统菜单业务服务。
 * 负责菜单树查询与组装、按当前用户权限过滤菜单、菜单级联删除及角色菜单关联清理。
 * 树构建采用 parentId 分组（O(n)）；删除子树时按层级查询 id，避免全表加载。
 *
 * @author xue_mz
 * date 2024/04/08 14:27
 */
@Service
public class SysMenuService extends ServiceImpl<SysMenuMapper, SysMenuDo> {

    @Resource
    private SysRoleMenuService sysRoleMenuService;

    /**
     * 获取完整系统菜单树（管理端，含全部菜单）
     *
     * @return 按 orderNum 排序的菜单树，节点含 children 与 meta
     */
    public List<SysMenuDo> sysMenuTree() {
        return getMenuTree(list());
    }

    /**
     * 根据当前登录用户权限获取菜单树（前端路由用）。
     * 通过用户角色关联查询可访问菜单，按 menuId 去重后组装树结构。
     *
     * @return 当前用户可见的菜单树；无权限时返回空列表
     */
    public List<SysMenuDo> sysMenuTreeByToken() {
        List<SysMenuDo> sysMenuDos = getMenuByToken();
        if (sysMenuDos == null || sysMenuDos.isEmpty()) {
            return new ArrayList<>();
        }
        sysMenuDos = sysMenuDos.stream().filter(Objects::nonNull).collect(Collectors.collectingAndThen(
                Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(SysMenuDo::getMenuId))), ArrayList::new));
        return getMenuTree(sysMenuDos);
    }

    /**
     * 根据当前登录账号查询其角色下的菜单列表（扁平结构，未建树）
     *
     * @return 菜单实体列表
     */
    public List<SysMenuDo> getMenuByToken() {
        return baseMapper.getMenuBySysUserAccount(SecurityUtils.getCurrentAccount());
    }

    /**
     * 将扁平菜单列表构建为树结构。
     * 按 parentId 分组后递归挂载子节点，同级按 orderNum 排序；parentId 为 null 的节点会被忽略。
     *
     * @param sysMenuDos 扁平菜单列表
     * @return 根节点（parentId = 0）菜单树
     */
    private List<SysMenuDo> getMenuTree(List<SysMenuDo> sysMenuDos) {
        // 入参为空时直接返回空树
        if (sysMenuDos == null || sysMenuDos.isEmpty()) {
            return new ArrayList<>();
        }

        // parentId -> 直接子菜单列表，一次遍历完成分组
        Map<Long, List<SysMenuDo>> childrenByParentId = new HashMap<>();
        for (SysMenuDo menu : sysMenuDos) {
            // 跳过无效节点；parentId 为 null 的菜单不参与建树
            if (menu == null || menu.getParentId() == null) {
                continue;
            }
            // 将当前菜单加入其父节点对应的子列表
            childrenByParentId.computeIfAbsent(menu.getParentId(), k -> new ArrayList<>()).add(menu);
        }

        // 同级菜单按 orderNum 升序排序，null 值排在最后
        Comparator<SysMenuDo> orderComparator = Comparator.comparing(
                SysMenuDo::getOrderNum, Comparator.nullsLast(Comparator.naturalOrder()));
        childrenByParentId.values().forEach(list -> list.sort(orderComparator));

        // 从顶级菜单（parentId = 0）开始递归挂载子节点并设置 meta
        return buildMenuChildren(childrenByParentId, (long) Constants.PRIMARY_MENU_PARENT_ID);
    }

    /**
     * 从 parentId 分组 Map 中递归组装指定父节点下的子菜单树。
     *
     * @param childrenByParentId parentId -> 直接子菜单列表
     * @param parentId           父菜单 id
     * @return 子菜单树（含嵌套 children 与 meta）
     */
    private List<SysMenuDo> buildMenuChildren(Map<Long, List<SysMenuDo>> childrenByParentId, Long parentId) {
        List<SysMenuDo> children = childrenByParentId.get(parentId);
        if (children == null || children.isEmpty()) {
            return new ArrayList<>();
        }
        for (SysMenuDo menu : children) {
            menu.setChildren(buildMenuChildren(childrenByParentId, menu.getMenuId()));
            setMeta(menu);
        }
        return new ArrayList<>(children);
    }

    /**
     * 将菜单路由展示字段封装为 meta，供前端路由组件使用。
     *
     * @param sysMenuDo 菜单实体（会写入 meta 字段）
     */
    private void setMeta(SysMenuDo sysMenuDo) {
        IterateSysMenuVo iterateSysMenuVo = new IterateSysMenuVo();
        iterateSysMenuVo.setHidden(sysMenuDo.getHidden());
        iterateSysMenuVo.setAlwaysShow(sysMenuDo.getAlwaysShow());
        iterateSysMenuVo.setTitle(sysMenuDo.getTitle());
        iterateSysMenuVo.setIcon(sysMenuDo.getIcon());
        iterateSysMenuVo.setAffix(sysMenuDo.getAffix());
        iterateSysMenuVo.setI18nKey(sysMenuDo.getI18nKey());
        iterateSysMenuVo.setNoTagsView(sysMenuDo.getNoTagsView());
        iterateSysMenuVo.setKeepAlive(sysMenuDo.getKeepAlive());
        iterateSysMenuVo.setIsLink(sysMenuDo.getIsLink());
        sysMenuDo.setMeta(iterateSysMenuVo);
    }


    /**
     * 根据角色编码查询非顶级菜单 id 列表（parentId != 0）
     *
     * @param roleCode 角色编码
     * @return 菜单 id 列表
     */
    public List<Long> getMenuIdByRoleCode(String roleCode) {
        return baseMapper.getMenuIdByRoleCode(roleCode);
    }

    /**
     * 删除指定菜单及其所有子孙菜单，并同步清理角色菜单关联。
     *
     * @param menuId 菜单 id
     * @return 删除成功返回 true
     * @throws BusinessException 菜单 id 为空或删除失败时抛出
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeSysMenuAndSysRoleMenuByMenuId(String menuId) {
        DataVerifyUtils.objIsBlankError(menuId);

        List<Long> menuIdAndAllChildMenuId = collectMenuIdAndDescendantIds(Long.valueOf(menuId));

        if (!removeByIds(menuIdAndAllChildMenuId)) {
            throw new BusinessException(CustomExceptionEnums.REMOVE_MENU_FAILED);
        }
        if (!sysRoleMenuService.removeSysRoleMenuByMenuIds(menuIdAndAllChildMenuId)) {
            throw new BusinessException(CustomExceptionEnums.REMOVE_MENU_FAILED);
        }
        return true;
    }

    /**
     * 按层级 BFS 收集菜单及其所有子孙菜单 id，每层仅查询直接子节点 id，避免全表加载。
     *
     * @param menuId 起始菜单 id
     * @return 包含自身在内的待删除菜单 id 列表
     */
    private List<Long> collectMenuIdAndDescendantIds(Long menuId) {
        List<Long> menuIds = new ArrayList<>();
        menuIds.add(menuId);

        List<Long> parentIds = new ArrayList<>();
        parentIds.add(menuId);
        while (!parentIds.isEmpty()) {
            LambdaQueryWrapper<SysMenuDo> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.in(SysMenuDo::getParentId, parentIds).select(SysMenuDo::getMenuId);
            List<SysMenuDo> children = list(queryWrapper);
            if (children.isEmpty()) {
                break;
            }
            parentIds = children.stream()
                    .map(SysMenuDo::getMenuId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            menuIds.addAll(parentIds);
        }
        return menuIds;
    }
}
