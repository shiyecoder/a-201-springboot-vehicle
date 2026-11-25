package com.vehicle;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码加密测试工具类
 * 直接运行 main 方法即可生成 BCrypt 加密后的密码
 */
public class PasswordEncryptTest {

    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public static void main(String[] args) {
        String[] passwords = {"123456", "admin123", "test123", "666666"};

        System.out.println("========== BCrypt 密码加密工具 ==========\n");

        for (String pwd : passwords) {
            String encoded = encoder.encode(pwd);
            System.out.println("明文: " + pwd);
            System.out.println("密文: " + encoded);
            System.out.println("验证: " + encoder.matches(pwd, encoded));
            System.out.println();
        }

        System.out.println("========== 自定义密码加密 ==========\n");
        String custom = "123456";
        System.out.println("明文: " + custom);
        System.out.println("密文: " + encoder.encode(custom));
    }
}
