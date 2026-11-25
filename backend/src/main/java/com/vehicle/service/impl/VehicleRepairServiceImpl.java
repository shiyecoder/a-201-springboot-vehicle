package com.vehicle.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vehicle.common.PageResult;
import com.vehicle.common.Result;
import com.vehicle.entity.Vehicle;
import com.vehicle.entity.VehicleRepair;
import com.vehicle.mapper.VehicleMapper;
import com.vehicle.mapper.VehicleRepairMapper;
import com.vehicle.service.VehicleRepairService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 维修保养Service实现类
 */
@Service
public class VehicleRepairServiceImpl extends ServiceImpl<VehicleRepairMapper, VehicleRepair> implements VehicleRepairService {

    @Autowired
    private VehicleRepairMapper repairMapper;

    @Autowired
    private VehicleMapper vehicleMapper;

    @Override
    public Result<Object> getPage(Integer pageNum, Integer pageSize, String plateNumber, String repairType, String startDate, String endDate) {
        Page<VehicleRepair> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<VehicleRepair> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(plateNumber), VehicleRepair::getPlateNumber, plateNumber)
               .eq(StringUtils.hasText(repairType), VehicleRepair::getRepairType, repairType)
               .ge(StringUtils.hasText(startDate), VehicleRepair::getRepairDate, startDate)
               .le(StringUtils.hasText(endDate), VehicleRepair::getRepairDate, endDate)
               .orderByDesc(VehicleRepair::getCreateTime);
        Page<VehicleRepair> result = repairMapper.selectPage(page, wrapper);
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize()));
    }

    @Override
    @Transactional
    public Result<Object> add(VehicleRepair repair) {
        if (repair.getVehicleId() != null) {
            Vehicle v = vehicleMapper.selectById(repair.getVehicleId());
            if (v == null) return Result.error("车辆不存在");
            if ("已报废".equals(v.getStatus())) return Result.error("已报废车辆不可送修");
            repair.setPlateNumber(v.getPlateNumber());
            v.setStatus("维修中");
            vehicleMapper.updateById(v);
        }
        repair.setStatus("维修中");
        repair.setCreateTime(new Date());
        repairMapper.insert(repair);
        return Result.success("新增成功");
    }

    @Override
    @Transactional
    public Result<Object> complete(Long id, String actualFinishDate, Double actualCost) {
        VehicleRepair repair = repairMapper.selectById(id);
        if (repair == null) return Result.error("记录不存在");
        if ("已完成".equals(repair.getStatus())) return Result.error("该维修记录已完成");

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            repair.setActualFinishDate(sdf.parse(actualFinishDate));
        } catch (ParseException e) {
            repair.setActualFinishDate(new Date());
        }
        repair.setActualCost(BigDecimal.valueOf(actualCost));
        repair.setStatus("已完成");
        repairMapper.updateById(repair);

        // 恢复车辆状态（仅当车辆仍为维修中时才恢复为空闲）
        if (repair.getVehicleId() != null) {
            Vehicle vehicle = vehicleMapper.selectById(repair.getVehicleId());
            if (vehicle != null && "维修中".equals(vehicle.getStatus())) {
                vehicle.setStatus("空闲");
                vehicleMapper.updateById(vehicle);
            }
        }
        return Result.success("维修完成");
    }

    @Override
    public Result<Object> getDetail(Long id) {
        VehicleRepair repair = repairMapper.selectById(id);
        if (repair == null) return Result.error("记录不存在");
        return Result.success(repair);
    }
}
