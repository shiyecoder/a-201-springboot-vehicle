package com.vehicle.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vehicle.entity.SysRole;
import com.vehicle.common.Result;

import java.util.List;

/**
 * 角色Service接口
 */
public interface SysRoleService extends IService<SysRole> {

    /** 分页查询角色 */
    Result<Object> getRolePage(Integer pageNum, Integer pageSize, String roleName);

    /** 查询所有角色 */
    Result<Object> getAllRoles();

    /** 新增角色 */
    Result<Object> addRole(SysRole role);

    /** 修改角色 */
    Result<Object> updateRole(SysRole role);

    /** 删除角色 */
    Result<Object> deleteRole(Long roleId);

    /** 获取角色详情（含菜单ID） */
    Result<Object> getRoleDetail(Long roleId);

    /** 为角色分配菜单 */
    Result<Object> assignMenus(Long roleId, List<Long> menuIds);
}
