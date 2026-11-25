package com.vehicle.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 驾驶员实体类
 */
@Data
@TableName("driver")
public class Driver implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 驾驶员ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 姓名 */
    private String name;

    /** 性别 */
    private Integer sex;

    /** 手机号 */
    private String phone;

    /** 身份证号 */
    private String idCard;

    /** 驾照号 */
    private String licenseNumber;

    /** 驾照类型 */
    private String licenseType;

    /** 驾照有效期 */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date licenseExpireDate;

    /** 驾照照片 */
    private String licensePhoto;

    /** 入职日期 */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date entryDate;

    /** 状态 */
    private String status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;
}
