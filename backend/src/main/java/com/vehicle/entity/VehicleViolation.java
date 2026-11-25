package com.vehicle.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 违章记录实体类
 */
@Data
@TableName("vehicle_violation")
public class VehicleViolation implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 车辆ID */
    private Long vehicleId;

    /** 车牌号 */
    private String plateNumber;

    /** 驾驶员ID */
    private Long driverId;

    /** 驾驶员姓名 */
    private String driverName;

    /** 违章时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date violationTime;

    /** 违章地点 */
    private String violationPlace;

    /** 违章类型 */
    private String violationType;

    /** 罚款金额 */
    private BigDecimal fineAmount;

    /** 扣分数 */
    private Integer deductPoints;

    /** 违章描述 */
    private String description;

    /** 处理状态 */
    private String status;

    /** 处理时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date handleTime;

    /** 处理人 */
    private String handleUser;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}
