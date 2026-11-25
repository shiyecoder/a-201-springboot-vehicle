package com.vehicle.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vehicle.entity.VehicleInspection;
import com.vehicle.common.Result;

/**
 * 年检管理Service接口
 */
public interface VehicleInspectionService extends IService<VehicleInspection> {
    Result<Object> getPage(Integer pageNum, Integer pageSize, String plateNumber, String result, String startDate, String endDate);
    Result<Object> add(VehicleInspection inspection);
    Result<Object> update(VehicleInspection inspection);
    Result<Object> delete(Long id);
}
