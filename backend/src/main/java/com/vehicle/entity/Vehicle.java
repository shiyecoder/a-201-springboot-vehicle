package com.vehicle.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 车辆信息实体类
 */
@Data
@TableName("vehicle")
public class Vehicle implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 车辆ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 车牌号 */
    private String plateNumber;

    /** 品牌 */
    private String brand;

    /** 型号 */
    private String model;

    /** 车辆类型 */
    private String vehicleType;

    /** 颜色 */
    private String color;

    /** 座位数 */
    private Integer seats;

    /** 发动机号 */
    private String engineNumber;

    /** 车架号 */
    private String frameNumber;

    /** 购买日期 */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date purchaseDate;

    /** 购买价格 */
    private BigDecimal purchasePrice;

    /** 所属部门 */
    private String dept;

    /** 车辆状态 */
    private String status;

    /** 车辆照片（多张逗号分隔） */
    private String photos;

    /** 报废原因 */
    private String scrapReason;

    /** 报废日期 */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date scrapDate;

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
