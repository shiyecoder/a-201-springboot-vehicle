package com.vehicle.controller;

import com.vehicle.common.Result;
import com.vehicle.entity.SysMenu;
import com.vehicle.service.SysMenuService;
import com.vehicle.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 菜单管理控制器
 */
@RestController
@RequestMapping("/sys/menu")
public class SysMenuController {

    @Autowired
    private SysMenuService sysMenuService;

    @Autowired
    private JwtUtils jwtUtils;

    /** 获取菜单树（全部） */
    @GetMapping("/tree")
    public Result<Object> getMenuTree() {
        return sysMenuService.getMenuTree();
    }

    /** 获取当前用户的菜单树 */
    @GetMapping("/userTree")
    public Result<Object> getUserMenuTree(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Result.unauthorized("未登录或token已过期");
        }
        String token = authHeader.substring(7);
        Long userId = jwtUtils.getUserIdFromToken(token);
        return sysMenuService.getMenuTreeByUserId(userId);
    }

    /** 获取所有菜单列表（用于角色分配） */
    @GetMapping("/all")
    public Result<Object> getAllMenuList() {
        return sysMenuService.getAllMenuList();
    }

    /** 新增菜单 */
    @PreAuthorize("hasRole('admin')")
    @PostMapping
    public Result<Object> add(@RequestBody SysMenu menu) {
        return sysMenuService.addMenu(menu);
    }

    /** 修改菜单 */
    @PreAuthorize("hasRole('admin')")
    @PutMapping
    public Result<Object> update(@RequestBody SysMenu menu) {
        return sysMenuService.updateMenu(menu);
    }

    /** 删除菜单 */
    @PreAuthorize("hasRole('admin')")
    @DeleteMapping("/{id}")
    public Result<Object> delete(@PathVariable Long id) {
        return sysMenuService.deleteMenu(id);
    }
}
