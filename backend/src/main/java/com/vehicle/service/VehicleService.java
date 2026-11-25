package com.vehicle.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vehicle.entity.Vehicle;
import com.vehicle.common.Result;

/**
 * 车辆Service接口
 */
public interface VehicleService extends IService<Vehicle> {
    Result<Object> getPage(Integer pageNum, Integer pageSize, String plateNumber, String vehicleType, String status, String dept);
    Result<Object> getDetail(Long id);
    Result<Object> add(Vehicle vehicle);
    Result<Object> update(Vehicle vehicle);
    Result<Object> delete(Long id);
    Result<Object> scrap(Long id, String scrapReason);
    Result<Object> getIdleVehicles();
}
