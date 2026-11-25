package com.vehicle.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vehicle.entity.VehicleRepair;
import com.vehicle.common.Result;

/**
 * 维修保养Service接口
 */
public interface VehicleRepairService extends IService<VehicleRepair> {
    Result<Object> getPage(Integer pageNum, Integer pageSize, String plateNumber, String repairType, String startDate, String endDate);
    Result<Object> add(VehicleRepair repair);
    Result<Object> complete(Long id, String actualFinishDate, Double actualCost);
    Result<Object> getDetail(Long id);
}
