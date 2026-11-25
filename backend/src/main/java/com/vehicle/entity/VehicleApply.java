package com.vehicle.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 用车申请实体类
 */
@Data
@TableName("vehicle_apply")
public class VehicleApply implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 申请人ID */
    private Long applyUserId;

    /** 申请人姓名 */
    private String applyUserName;

    /** 用车事由 */
    private String reason;

    /** 出发地 */
    private String departure;

    /** 目的地 */
    private String destination;

    /** 用车开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    /** 预计归还时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date expectedEndTime;

    /** 乘坐人数 */
    private Integer passengerCount;

    /** 备注 */
    private String remark;

    /** 申请状态 */
    private String status;

    /** 分配车辆ID */
    private Long vehicleId;

    /** 分配驾驶员ID */
    private Long driverId;

    /** 审批人ID */
    private Long approveUserId;

    /** 审批人姓名 */
    private String approveUserName;

    /** 审批时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approveTime;

    /** 驳回原因 */
    private String rejectReason;

    /** 实际归还时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualEndTime;

    /** 行驶里程 */
    private BigDecimal mileage;

    /** 申请时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date applyTime;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 分配的车牌号（非数据库字段） */
    @TableField(exist = false)
    private String plateNumber;

    /** 分配的驾驶员姓名（非数据库字段） */
    @TableField(exist = false)
    private String driverName;
}
