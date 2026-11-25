package com.vehicle.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vehicle.entity.SysMenu;
import com.vehicle.common.Result;

import java.util.List;

/**
 * 菜单Service接口
 */
public interface SysMenuService extends IService<SysMenu> {

    /** 获取菜单树 */
    Result<Object> getMenuTree();

    /** 根据用户ID获取菜单树 */
    Result<Object> getMenuTreeByUserId(Long userId);

    /** 新增菜单 */
    Result<Object> addMenu(SysMenu menu);

    /** 修改菜单 */
    Result<Object> updateMenu(SysMenu menu);

    /** 删除菜单 */
    Result<Object> deleteMenu(Long menuId);

    /** 获取所有菜单列表（用于角色分配） */
    Result<Object> getAllMenuList();
}
