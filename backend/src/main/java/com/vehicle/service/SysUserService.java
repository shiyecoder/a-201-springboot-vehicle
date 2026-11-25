package com.vehicle.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vehicle.entity.SysUser;
import com.vehicle.common.Result;

import java.util.Map;

/**
 * 用户Service接口
 */
public interface SysUserService extends IService<SysUser> {

    /** 用户登录 */
    Result<Map<String, Object>> login(String username, String password, String captcha, String captchaKey);

    /** 用户注册 */
    Result<Object> register(SysUser user);

    /** 分页查询用户列表 */
    Result<Object> getUserPage(Integer pageNum, Integer pageSize, String username, String realName, Integer status);

    /** 获取用户详情 */
    Result<Object> getUserInfo(Long userId);

    /** 新增用户 */
    Result<Object> addUser(SysUser user);

    /** 修改用户 */
    Result<Object> updateUser(SysUser user);

    /** 删除用户 */
    Result<Object> deleteUser(Long userId);

    /** 重置密码 */
    Result<Object> resetPassword(Long userId);

    /** 修改个人信息 */
    Result<Object> updateProfile(SysUser user);

    /** 修改密码 */
    Result<Object> updatePassword(Long userId, String oldPassword, String newPassword);

    /** 更新头像 */
    Result<Object> updateAvatar(Long userId, String avatar);

    /** 获取当前登录用户信息 */
    Result<Object> getCurrentUser(String username);
}
