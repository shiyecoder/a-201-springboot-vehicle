package com.vehicle.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vehicle.common.PageResult;
import com.vehicle.common.Result;
import com.vehicle.entity.SysUser;
import com.vehicle.entity.SysUserRole;
import com.vehicle.mapper.SysUserMapper;
import com.vehicle.mapper.SysUserRoleMapper;
import com.vehicle.service.SysUserService;
import com.vehicle.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户Service实现类
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    /** 验证码缓存（简易实现，生产环境应使用Redis） */
    public static final Map<String, String> CAPTCHA_CACHE = new HashMap<>();

    /**
     * 用户登录
     */
    @Override
    public Result<Map<String, Object>> login(String username, String password, String captcha, String captchaKey) {
        // 验证码校验
        if (StringUtils.hasText(captchaKey)) {
            String cacheCaptcha = CAPTCHA_CACHE.get(captchaKey);
            CAPTCHA_CACHE.remove(captchaKey);
            if (cacheCaptcha == null || !cacheCaptcha.equalsIgnoreCase(captcha)) {
                return Result.error(400, "验证码错误");
            }
        }

        // 查询用户
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, username)
                        .eq(SysUser::getDeleted, 0));

        if (user == null) {
            return Result.error(400, "用户名或密码错误");
        }

        // 检查账户是否被锁定
        if (user.getLockTime() != null) {
            long lockMillis = System.currentTimeMillis() - user.getLockTime().getTime();
            if (lockMillis < 30 * 60 * 1000) {
                return Result.error(400, "账户已被锁定，请30分钟后重试");
            } else {
                // 达到锁定时间，解锁
                user.setLoginFailCount(0);
                user.setLockTime(null);
                sysUserMapper.updateById(user);
            }
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            return Result.error(400, "该账户已被禁用");
        }

        // 验证密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            // 密码错误，增加失败计数
            int failCount = (user.getLoginFailCount() == null ? 0 : user.getLoginFailCount()) + 1;
            user.setLoginFailCount(failCount);
            if (failCount >= 5) {
                user.setLockTime(new Date());
            }
            sysUserMapper.updateById(user);
            return Result.error(400, "用户名或密码错误，剩余尝试次数：" + (5 - failCount));
        }

        // 登录成功，重置失败计数
        user.setLoginFailCount(0);
        user.setLockTime(null);
        sysUserMapper.updateById(user);

        // 生成Token
        String token = jwtUtils.generateToken(user.getId(), user.getUsername());

        // 查询角色
        List<String> roles = sysUserMapper.selectRoleKeysByUserId(user.getId());

        // 构建返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("avatar", user.getAvatar());
        data.put("roles", roles);

        return Result.success("登录成功", data);
    }

    /**
     * 用户注册
     */
    @Override
    @Transactional
    public Result<Object> register(SysUser user) {
        // 检查用户名是否已存在
        Long count = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, user.getUsername())
                        .eq(SysUser::getDeleted, 0));
        if (count > 0) {
            return Result.error("用户名已存在");
        }

        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(1);
        user.setCreateTime(new Date());
        sysUserMapper.insert(user);

        // 默认分配普通员工角色
        SysUserRole userRole = new SysUserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId(3L); // 普通员工角色ID
        sysUserRoleMapper.insert(userRole);

        return Result.success("注册成功");
    }

    /**
     * 分页查询用户列表
     */
    @Override
    public Result<Object> getUserPage(Integer pageNum, Integer pageSize, String username, String realName, Integer status) {
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(username), SysUser::getUsername, username)
               .like(StringUtils.hasText(realName), SysUser::getRealName, realName)
               .eq(status != null, SysUser::getStatus, status)
               .orderByDesc(SysUser::getCreateTime);

        Page<SysUser> result = sysUserMapper.selectPage(page, wrapper);

        // 查询角色信息
        result.getRecords().forEach(u -> {
            u.setPassword(null); // 不返回密码
            SysUser userWithRoles = sysUserMapper.selectUserWithRoles(u.getId());
            if (userWithRoles != null) {
                u.setRoles(userWithRoles.getRoles());
                if (userWithRoles.getRoles() != null) {
                    u.setRoleIds(userWithRoles.getRoles().stream()
                            .map(r -> r.getId()).collect(Collectors.toList()));
                }
            }
        });

        PageResult<SysUser> pageResult = new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
        return Result.success(pageResult);
    }

    /**
     * 获取用户详情
     */
    @Override
    public Result<Object> getUserInfo(Long userId) {
        SysUser user = sysUserMapper.selectUserWithRoles(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setPassword(null);
        if (user.getRoles() != null) {
            user.setRoleIds(user.getRoles().stream()
                    .map(r -> r.getId()).collect(Collectors.toList()));
        }
        return Result.success(user);
    }

    /**
     * 新增用户
     */
    @Override
    @Transactional
    public Result<Object> addUser(SysUser user) {
        // 检查用户名唯一性
        Long count = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, user.getUsername())
                        .eq(SysUser::getDeleted, 0));
        if (count > 0) {
            return Result.error("用户名已存在");
        }

        // 默认密码 123456
        user.setPassword(passwordEncoder.encode("123456"));
        user.setCreateTime(new Date());
        sysUserMapper.insert(user);

        // 保存用户角色关联
        if (user.getRoleIds() != null) {
            for (Long roleId : user.getRoleIds()) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(user.getId());
                userRole.setRoleId(roleId);
                sysUserRoleMapper.insert(userRole);
            }
        }

        return Result.success("新增成功");
    }

    /**
     * 修改用户
     */
    @Override
    @Transactional
    public Result<Object> updateUser(SysUser user) {
        SysUser existing = sysUserMapper.selectById(user.getId());
        if (existing == null) {
            return Result.error("用户不存在");
        }

        // 不允许修改密码
        user.setPassword(null);
        user.setUpdateTime(new Date());
        sysUserMapper.updateById(user);

        // 更新角色关联
        if (user.getRoleIds() != null) {
            sysUserRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>()
                    .eq(SysUserRole::getUserId, user.getId()));
            for (Long roleId : user.getRoleIds()) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(user.getId());
                userRole.setRoleId(roleId);
                sysUserRoleMapper.insert(userRole);
            }
        }

        return Result.success("修改成功");
    }

    /**
     * 删除用户（逻辑删除）
     */
    @Override
    public Result<Object> deleteUser(Long userId) {
        if (userId == 1L) {
            return Result.error("不能删除超级管理员");
        }
        sysUserMapper.deleteById(userId);
        return Result.success("删除成功");
    }

    /**
     * 重置密码为 123456
     */
    @Override
    public Result<Object> resetPassword(Long userId) {
        SysUser user = new SysUser();
        user.setId(userId);
        user.setPassword(passwordEncoder.encode("123456"));
        user.setLoginFailCount(0);
        user.setLockTime(null);
        sysUserMapper.updateById(user);
        return Result.success("密码已重置为 123456");
    }

    /**
     * 修改个人信息
     */
    @Override
    public Result<Object> updateProfile(SysUser user) {
        SysUser update = new SysUser();
        update.setId(user.getId());
        update.setRealName(user.getRealName());
        update.setPhone(user.getPhone());
        update.setEmail(user.getEmail());
        update.setSex(user.getSex());
        update.setUpdateTime(new Date());
        sysUserMapper.updateById(update);
        return Result.success("修改成功");
    }

    /**
     * 修改密码
     */
    @Override
    public Result<Object> updatePassword(Long userId, String oldPassword, String newPassword) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return Result.error("原密码错误");
        }
        SysUser update = new SysUser();
        update.setId(userId);
        update.setPassword(passwordEncoder.encode(newPassword));
        sysUserMapper.updateById(update);
        return Result.success("密码修改成功");
    }

    /**
     * 更新头像
     */
    @Override
    public Result<Object> updateAvatar(Long userId, String avatar) {
        SysUser update = new SysUser();
        update.setId(userId);
        update.setAvatar(avatar);
        sysUserMapper.updateById(update);
        return Result.success(avatar);
    }

    /**
     * 获取当前登录用户信息
     */
    @Override
    public Result<Object> getCurrentUser(String username) {
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, username)
                        .eq(SysUser::getDeleted, 0));
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setPassword(null);

        // 查询角色
        List<String> roles = sysUserMapper.selectRoleKeysByUserId(user.getId());

        Map<String, Object> data = new HashMap<>();
        data.put("user", user);
        data.put("roles", roles);
        return Result.success(data);
    }
}
