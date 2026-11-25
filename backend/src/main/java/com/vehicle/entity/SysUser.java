package com.vehicle.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 用户实体类
 */
@Data
@TableName("sys_user")
public class SysUser implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户名 */
    private String username;

    /** 密码 */
    private String password;

    /** 真实姓名 */
    private String realName;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 头像路径 */
    private String avatar;

    /** 性别(0-未知 1-男 2-女) */
    private Integer sex;

    /** 状态(0-禁用 1-正常) */
    private Integer status;

    /** 登录失败次数 */
    private Integer loginFailCount;

    /** 锁定时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date lockTime;

    /** 部门 */
    private String dept;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 逻辑删除标识 */
    @TableLogic
    private Integer deleted;

    /** 角色列表（非数据库字段） */
    @TableField(exist = false)
    private List<SysRole> roles;

    /** 角色ID列表（非数据库字段） */
    @TableField(exist = false)
    private List<Long> roleIds;
}
