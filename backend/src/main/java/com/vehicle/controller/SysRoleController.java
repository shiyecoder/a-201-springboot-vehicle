package com.vehicle.controller;

import com.vehicle.annotation.OperLog;
import com.vehicle.common.Result;
import com.vehicle.entity.SysRole;
import com.vehicle.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 角色管理控制器
 */
@RestController
@RequestMapping("/sys/role")
public class SysRoleController {

    @Autowired
    private SysRoleService sysRoleService;

    /** 分页查询角色 */
    @PreAuthorize("hasRole('admin')")
    @GetMapping("/page")
    public Result<Object> page(@RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize,
                               @RequestParam(required = false) String roleName) {
        return sysRoleService.getRolePage(pageNum, pageSize, roleName);
    }

    /** 获取所有角色（用于下拉选择） */
    @GetMapping("/all")
    public Result<Object> all() {
        return sysRoleService.getAllRoles();
    }

    /** 获取角色详情 */
    @GetMapping("/{id}")
    public Result<Object> getDetail(@PathVariable Long id) {
        return sysRoleService.getRoleDetail(id);
    }

    /** 新增角色 */
    @PreAuthorize("hasRole('admin')")
    @OperLog(module = "角色管理", type = "新增", desc = "新增角色")
    @PostMapping
    public Result<Object> add(@RequestBody SysRole role) {
        return sysRoleService.addRole(role);
    }

    /** 修改角色 */
    @PreAuthorize("hasRole('admin')")
    @OperLog(module = "角色管理", type = "修改", desc = "修改角色")
    @PutMapping
    public Result<Object> update(@RequestBody SysRole role) {
        return sysRoleService.updateRole(role);
    }

    /** 删除角色 */
    @PreAuthorize("hasRole('admin')")
    @OperLog(module = "角色管理", type = "删除", desc = "删除角色")
    @DeleteMapping("/{id}")
    public Result<Object> delete(@PathVariable Long id) {
        return sysRoleService.deleteRole(id);
    }

    /** 为角色分配菜单 */
    @PreAuthorize("hasRole('admin')")
    @OperLog(module = "角色管理", type = "修改", desc = "分配菜单权限")
    @PostMapping("/assignMenus")
    public Result<Object> assignMenus(@RequestBody Map<String, Object> params) {
        Long roleId = Long.valueOf(params.get("roleId").toString());
        List<Long> menuIds = ((List<Integer>) params.get("menuIds")).stream()
                .map(Long::valueOf).collect(java.util.stream.Collectors.toList());
        return sysRoleService.assignMenus(roleId, menuIds);
    }
}
