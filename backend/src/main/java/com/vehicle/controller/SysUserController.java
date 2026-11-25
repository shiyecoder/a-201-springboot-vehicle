package com.vehicle.controller;

import com.vehicle.annotation.OperLog;
import com.vehicle.common.Result;
import com.vehicle.entity.SysUser;
import com.vehicle.service.SysUserService;
import com.vehicle.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/sys/user")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private JwtUtils jwtUtils;

    /** 分页查询用户列表 */
    @PreAuthorize("hasRole('admin')")
    @GetMapping("/page")
    public Result<Object> page(@RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize,
                               @RequestParam(required = false) String username,
                               @RequestParam(required = false) String realName,
                               @RequestParam(required = false) Integer status) {
        return sysUserService.getUserPage(pageNum, pageSize, username, realName, status);
    }

    /** 获取用户详情 */
    @GetMapping("/{id}")
    public Result<Object> getInfo(@PathVariable Long id) {
        return sysUserService.getUserInfo(id);
    }

    /** 新增用户 */
    @PreAuthorize("hasRole('admin')")
    @OperLog(module = "用户管理", type = "新增", desc = "新增用户")
    @PostMapping
    public Result<Object> add(@RequestBody SysUser user) {
        return sysUserService.addUser(user);
    }

    /** 修改用户 */
    @PreAuthorize("hasRole('admin')")
    @OperLog(module = "用户管理", type = "修改", desc = "修改用户信息")
    @PutMapping
    public Result<Object> update(@RequestBody SysUser user) {
        return sysUserService.updateUser(user);
    }

    /** 删除用户 */
    @PreAuthorize("hasRole('admin')")
    @OperLog(module = "用户管理", type = "删除", desc = "删除用户")
    @DeleteMapping("/{id}")
    public Result<Object> delete(@PathVariable Long id) {
        return sysUserService.deleteUser(id);
    }

    /** 重置密码 */
    @PreAuthorize("hasRole('admin')")
    @OperLog(module = "用户管理", type = "修改", desc = "重置用户密码")
    @PutMapping("/resetPassword/{id}")
    public Result<Object> resetPassword(@PathVariable Long id) {
        return sysUserService.resetPassword(id);
    }

    /** 获取当前登录用户信息 */
    @GetMapping("/current")
    public Result<Object> getCurrentUser(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Result.unauthorized("未登录或token已过期");
        }
        String token = authHeader.substring(7);
        String username = jwtUtils.getUsernameFromToken(token);
        return sysUserService.getCurrentUser(username);
    }

    /** 修改个人信息 */
    @PutMapping("/profile")
    public Result<Object> updateProfile(@RequestBody SysUser user) {
        return sysUserService.updateProfile(user);
    }

    /** 修改密码 */
    @PutMapping("/password")
    public Result<Object> updatePassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Result.unauthorized("未登录或token已过期");
        }
        String token = authHeader.substring(7);
        Long userId = jwtUtils.getUserIdFromToken(token);
        return sysUserService.updatePassword(userId, params.get("oldPassword"), params.get("newPassword"));
    }

    /** 更新头像 */
    @PutMapping("/avatar")
    public Result<Object> updateAvatar(@RequestBody Map<String, String> params, HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Result.unauthorized("未登录或token已过期");
        }
        String token = authHeader.substring(7);
        Long userId = jwtUtils.getUserIdFromToken(token);
        return sysUserService.updateAvatar(userId, params.get("avatar"));
    }
}
