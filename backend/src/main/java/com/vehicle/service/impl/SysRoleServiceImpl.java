package com.vehicle.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vehicle.common.PageResult;
import com.vehicle.common.Result;
import com.vehicle.entity.SysRole;
import com.vehicle.entity.SysRoleMenu;
import com.vehicle.entity.SysUserRole;
import com.vehicle.mapper.SysRoleMapper;
import com.vehicle.mapper.SysRoleMenuMapper;
import com.vehicle.mapper.SysUserRoleMapper;
import com.vehicle.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色Service实现类
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    @Override
    public Result<Object> getRolePage(Integer pageNum, Integer pageSize, String roleName) {
        Page<SysRole> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(roleName), SysRole::getRoleName, roleName)
               .orderByAsc(SysRole::getSort);
        Page<SysRole> result = sysRoleMapper.selectPage(page, wrapper);
        PageResult<SysRole> pageResult = new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
        return Result.success(pageResult);
    }

    @Override
    public Result<Object> getAllRoles() {
        List<SysRole> roles = sysRoleMapper.selectList(
                new LambdaQueryWrapper<SysRole>().eq(SysRole::getStatus, 1).orderByAsc(SysRole::getSort));
        return Result.success(roles);
    }

    @Override
    @Transactional
    public Result<Object> addRole(SysRole role) {
        // 检查角色标识唯一
        Long count = sysRoleMapper.selectCount(
                new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getRoleKey, role.getRoleKey())
                        .eq(SysRole::getDeleted, 0));
        if (count > 0) {
            return Result.error("角色标识已存在");
        }
        role.setCreateTime(new Date());
        sysRoleMapper.insert(role);

        // 保存角色菜单关联
        if (role.getMenuIds() != null) {
            for (Long menuId : role.getMenuIds()) {
                SysRoleMenu rm = new SysRoleMenu();
                rm.setRoleId(role.getId());
                rm.setMenuId(menuId);
                sysRoleMenuMapper.insert(rm);
            }
        }
        return Result.success("新增成功");
    }

    @Override
    @Transactional
    public Result<Object> updateRole(SysRole role) {
        role.setUpdateTime(new Date());
        sysRoleMapper.updateById(role);

        // 更新菜单关联
        if (role.getMenuIds() != null) {
            sysRoleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>()
                    .eq(SysRoleMenu::getRoleId, role.getId()));
            for (Long menuId : role.getMenuIds()) {
                SysRoleMenu rm = new SysRoleMenu();
                rm.setRoleId(role.getId());
                rm.setMenuId(menuId);
                sysRoleMenuMapper.insert(rm);
            }
        }
        return Result.success("修改成功");
    }

    @Override
    public Result<Object> deleteRole(Long roleId) {
        // 检查是否有用户绑定
        Long count = sysUserRoleMapper.selectCount(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getRoleId, roleId));
        if (count > 0) {
            return Result.error("该角色已被用户绑定，无法删除");
        }
        sysRoleMapper.deleteById(roleId);
        // 删除菜单关联
        sysRoleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>()
                .eq(SysRoleMenu::getRoleId, roleId));
        return Result.success("删除成功");
    }

    @Override
    public Result<Object> getRoleDetail(Long roleId) {
        SysRole role = sysRoleMapper.selectById(roleId);
        if (role == null) {
            return Result.error("角色不存在");
        }
        // 查询菜单ID列表
        List<SysRoleMenu> roleMenus = sysRoleMenuMapper.selectList(
                new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, roleId));
        role.setMenuIds(roleMenus.stream().map(SysRoleMenu::getMenuId).collect(Collectors.toList()));
        return Result.success(role);
    }

    @Override
    @Transactional
    public Result<Object> assignMenus(Long roleId, List<Long> menuIds) {
        // 删除旧关联
        sysRoleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>()
                .eq(SysRoleMenu::getRoleId, roleId));
        // 新增关联
        if (menuIds != null) {
            for (Long menuId : menuIds) {
                SysRoleMenu rm = new SysRoleMenu();
                rm.setRoleId(roleId);
                rm.setMenuId(menuId);
                sysRoleMenuMapper.insert(rm);
            }
        }
        return Result.success("分配成功");
    }
}
