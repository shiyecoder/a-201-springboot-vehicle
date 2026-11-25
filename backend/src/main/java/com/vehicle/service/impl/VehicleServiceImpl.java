package com.vehicle.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vehicle.common.PageResult;
import com.vehicle.common.Result;
import com.vehicle.entity.Vehicle;
import com.vehicle.mapper.VehicleMapper;
import com.vehicle.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;

/**
 * 车辆Service实现类
 */
@Service
public class VehicleServiceImpl extends ServiceImpl<VehicleMapper, Vehicle> implements VehicleService {

    @Autowired
    private VehicleMapper vehicleMapper;

    @Override
    public Result<Object> getPage(Integer pageNum, Integer pageSize, String plateNumber, String vehicleType, String status, String dept) {
        Page<Vehicle> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Vehicle> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(plateNumber), Vehicle::getPlateNumber, plateNumber)
               .eq(StringUtils.hasText(vehicleType), Vehicle::getVehicleType, vehicleType)
               .eq(StringUtils.hasText(status), Vehicle::getStatus, status)
               .like(StringUtils.hasText(dept), Vehicle::getDept, dept)
               .orderByDesc(Vehicle::getCreateTime);
        Page<Vehicle> result = vehicleMapper.selectPage(page, wrapper);
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize()));
    }

    @Override
    public Result<Object> getDetail(Long id) {
        Vehicle vehicle = vehicleMapper.selectById(id);
        if (vehicle == null) return Result.error("车辆不存在");
        return Result.success(vehicle);
    }

    @Override
    public Result<Object> add(Vehicle vehicle) {
        // 检查车牌号唯一
        Long count = vehicleMapper.selectCount(new LambdaQueryWrapper<Vehicle>()
                .eq(Vehicle::getPlateNumber, vehicle.getPlateNumber()).eq(Vehicle::getDeleted, 0));
        if (count > 0) return Result.error("车牌号已存在");
        vehicle.setStatus("空闲");
        vehicle.setCreateTime(new Date());
        vehicleMapper.insert(vehicle);
        return Result.success("新增成功");
    }

    @Override
    public Result<Object> update(Vehicle vehicle) {
        vehicle.setUpdateTime(new Date());
        vehicleMapper.updateById(vehicle);
        return Result.success("修改成功");
    }

    @Override
    public Result<Object> delete(Long id) {
        vehicleMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @Override
    public Result<Object> scrap(Long id, String scrapReason) {
        Vehicle vehicle = new Vehicle();
        vehicle.setId(id);
        vehicle.setStatus("已报废");
        vehicle.setScrapReason(scrapReason);
        vehicle.setScrapDate(new Date());
        vehicleMapper.updateById(vehicle);
        return Result.success("报废成功");
    }

    @Override
    public Result<Object> getIdleVehicles() {
        List<Vehicle> list = vehicleMapper.selectList(new LambdaQueryWrapper<Vehicle>()
                .eq(Vehicle::getStatus, "空闲").eq(Vehicle::getDeleted, 0));
        return Result.success(list);
    }
}
