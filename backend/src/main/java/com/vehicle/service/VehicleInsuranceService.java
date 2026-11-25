package com.vehicle.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vehicle.entity.VehicleInsurance;
import com.vehicle.common.Result;

/**
 * 保险管理Service接口
 */
public interface VehicleInsuranceService extends IService<VehicleInsurance> {
    Result<Object> getPage(Integer pageNum, Integer pageSize, String plateNumber, String insuranceType, String status);
    Result<Object> add(VehicleInsurance insurance);
    Result<Object> update(VehicleInsurance insurance);
    Result<Object> delete(Long id);
}
