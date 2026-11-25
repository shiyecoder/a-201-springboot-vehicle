package com.vehicle.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vehicle.common.Result;
import com.vehicle.entity.SysMenu;
import com.vehicle.mapper.SysMenuMapper;
import com.vehicle.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单Service实现类
 */
@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {

    @Autowired
    private SysMenuMapper sysMenuMapper;

    /**
     * 获取完整菜单树
     */
    @Override
    public Result<Object> getMenuTree() {
        List<SysMenu> allMenus = sysMenuMapper.selectList(
                new LambdaQueryWrapper<SysMenu>().eq(SysMenu::getStatus, 1).eq(SysMenu::getVisible, 1).orderByAsc(SysMenu::getSort));
        List<SysMenu> tree = buildMenuTree(allMenus, 0L);
        return Result.success(tree);
    }

    /**
     * 根据用户ID获取菜单树
     */
    @Override
    public Result<Object> getMenuTreeByUserId(Long userId) {
        List<SysMenu> menus = sysMenuMapper.selectMenusByUserId(userId);
        List<SysMenu> tree = buildMenuTree(menus, 0L);
        return Result.success(tree);
    }

    /**
     * 新增菜单
     */
    @Override
    public Result<Object> addMenu(SysMenu menu) {
        menu.setCreateTime(new Date());
        sysMenuMapper.insert(menu);
        return Result.success("新增成功");
    }

    /**
     * 修改菜单
     */
    @Override
    public Result<Object> updateMenu(SysMenu menu) {
        menu.setUpdateTime(new Date());
        sysMenuMapper.updateById(menu);
        return Result.success("修改成功");
    }

    /**
     * 删除菜单
     */
    @Override
    public Result<Object> deleteMenu(Long menuId) {
        // 检查是否有子菜单
        Long count = sysMenuMapper.selectCount(
                new LambdaQueryWrapper<SysMenu>().eq(SysMenu::getParentId, menuId));
        if (count > 0) {
            return Result.error("存在子菜单，无法删除");
        }
        sysMenuMapper.deleteById(menuId);
        return Result.success("删除成功");
    }

    /**
     * 获取所有菜单列表
     */
    @Override
    public Result<Object> getAllMenuList() {
        List<SysMenu> allMenus = sysMenuMapper.selectList(
                new LambdaQueryWrapper<SysMenu>().orderByAsc(SysMenu::getSort));
        List<SysMenu> tree = buildMenuTree(allMenus, 0L);
        return Result.success(tree);
    }

    /**
     * 构建菜单树形结构（递归）
     * @param menus 所有菜单
     * @param parentId 父菜单ID
     * @return 树形菜单列表
     */
    private List<SysMenu> buildMenuTree(List<SysMenu> menus, Long parentId) {
        return menus.stream()
                .filter(m -> parentId.equals(m.getParentId()))
                .map(m -> {
                    m.setChildren(buildMenuTree(menus, m.getId()));
                    return m;
                })
                .collect(Collectors.toList());
    }
}
