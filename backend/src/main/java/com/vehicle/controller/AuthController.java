package com.vehicle.controller;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.vehicle.common.Result;
import com.vehicle.entity.SysUser;
import com.vehicle.service.SysUserService;
import com.vehicle.service.impl.SysUserServiceImpl;
import com.vehicle.annotation.OperLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 认证控制器 - 处理登录、注册、验证码等
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private DefaultKaptcha captchaProducer;

    /**
     * 用户登录
     */
    @OperLog(module = "系统登录", type = "登录", desc = "用户登录系统")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginForm) {
        String username = loginForm.get("username");
        String password = loginForm.get("password");
        String captcha = loginForm.get("captcha");
        String captchaKey = loginForm.get("captchaKey");
        return sysUserService.login(username, password, captcha, captchaKey);
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<Object> register(@RequestBody SysUser user) {
        return sysUserService.register(user);
    }

    /**
     * 获取验证码图片（Base64编码）
     */
    @GetMapping("/captcha")
    public Result<Map<String, String>> getCaptcha() {
        // 生成验证码文本
        String captchaText = captchaProducer.createText();
        // 生成验证码图片
        BufferedImage image = captchaProducer.createImage(captchaText);

        // 生成唯一Key
        String captchaKey = UUID.randomUUID().toString().replace("-", "");
        // 存入缓存
        SysUserServiceImpl.CAPTCHA_CACHE.put(captchaKey, captchaText);

        // 转换为Base64
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImageIO.write(image, "jpg", outputStream);
            String base64 = Base64.getEncoder().encodeToString(outputStream.toByteArray());

            Map<String, String> data = new HashMap<>();
            data.put("captchaKey", captchaKey);
            data.put("captchaImage", "data:image/jpeg;base64," + base64);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("验证码生成失败");
        }
    }
}
