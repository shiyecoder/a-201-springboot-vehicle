package com.vehicle.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vehicle.entity.Driver;
import com.vehicle.common.Result;

/**
 * 驾驶员Service接口
 */
public interface DriverService extends IService<Driver> {
    Result<Object> getPage(Integer pageNum, Integer pageSize, String name, String licenseType, String status);
    Result<Object> getDetail(Long id);
    Result<Object> add(Driver driver);
    Result<Object> update(Driver driver);
    Result<Object> delete(Long id);
    Result<Object> getActiveDrivers();
}
