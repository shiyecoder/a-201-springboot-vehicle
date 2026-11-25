package com.vehicle.config;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.google.code.kaptcha.util.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

/**
 * 验证码配置类
 */
@Configuration
public class CaptchaConfig {

    /**
     * 配置验证码生成器
     */
    @Bean
    public DefaultKaptcha captchaProducer() {
        DefaultKaptcha kaptcha = new DefaultKaptcha();
        Properties properties = new Properties();
        // 验证码图片宽度
        properties.setProperty("kaptcha.image.width", "150");
        // 验证码图片高度
        properties.setProperty("kaptcha.image.height", "50");
        // 验证码字体大小
        properties.setProperty("kaptcha.textproducer.font.size", "35");
        // 验证码字体颜色
        properties.setProperty("kaptcha.textproducer.font.color", "0,80,120");
        // 验证码字符个数
        properties.setProperty("kaptcha.textproducer.char.length", "4");
        // 验证码字符范围
        properties.setProperty("kaptcha.textproducer.char.string", "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ");
        // 无噪声
        properties.setProperty("kaptcha.noise.impl", "com.google.code.kaptcha.impl.NoNoise");
        // 背景颜色渐变开始
        properties.setProperty("kaptcha.background.clear.from", "white");
        // 背景颜色渐变结束
        properties.setProperty("kaptcha.background.clear.to", "white");
        Config config = new Config(properties);
        kaptcha.setConfig(config);
        return kaptcha;
    }
}
