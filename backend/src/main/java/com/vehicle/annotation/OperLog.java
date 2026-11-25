package com.vehicle.annotation;

import java.lang.annotation.*;

/**
 * 自定义操作日志注解
 * 标注在Controller方法上，用于AOP自动记录操作日志
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperLog {

    /** 操作模块 */
    String module() default "";

    /** 操作类型（登录/新增/修改/删除/审批等） */
    String type() default "";

    /** 操作描述 */
    String desc() default "";
}
