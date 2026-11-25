package com.vehicle;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 车辆管理信息系统启动类
 */
@SpringBootApplication
@MapperScan("com.vehicle.mapper")
public class VehicleApplication {

    public static void main(String[] args) {
        SpringApplication.run(VehicleApplication.class, args);
        System.out.println("========================================");
        System.out.println("  车辆管理信息系统启动成功！");
        System.out.println("  后端地址: http://localhost:8084/api");
        System.out.println("========================================");
    }
}
