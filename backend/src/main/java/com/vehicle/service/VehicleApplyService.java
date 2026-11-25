package com.vehicle.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vehicle.entity.VehicleApply;
import com.vehicle.common.Result;

/**
 * 用车申请Service接口
 */
public interface VehicleApplyService extends IService<VehicleApply> {
    Result<Object> getPage(Integer pageNum, Integer pageSize, String status, String applyUserName);
    Result<Object> getMyApply(Integer pageNum, Integer pageSize, Long userId, String status);
    Result<Object> getPendingList(Integer pageNum, Integer pageSize);
    Result<Object> getApprovedList(Integer pageNum, Integer pageSize);
    Result<Object> apply(VehicleApply apply);
    Result<Object> approve(Long id, Long vehicleId, Long driverId, Long approveUserId, String approveUserName);
    Result<Object> reject(Long id, String rejectReason, Long approveUserId, String approveUserName);
    Result<Object> cancel(Long id);
    Result<Object> returnVehicle(Long id, String actualEndTime, Double mileage);
}
