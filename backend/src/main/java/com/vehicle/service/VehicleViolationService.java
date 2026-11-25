package com.vehicle.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vehicle.entity.VehicleViolation;
import com.vehicle.common.Result;

/**
 * 违章管理Service接口
 */
public interface VehicleViolationService extends IService<VehicleViolation> {
    Result<Object> getPage(Integer pageNum, Integer pageSize, String plateNumber, String driverName, String status, String startDate, String endDate);
    Result<Object> add(VehicleViolation violation);
    Result<Object> handle(Long id, String handleUser);
}
