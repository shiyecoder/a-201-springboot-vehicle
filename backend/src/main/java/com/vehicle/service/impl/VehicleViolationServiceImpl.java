package com.vehicle.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vehicle.common.PageResult;
import com.vehicle.common.Result;
import com.vehicle.entity.VehicleViolation;
import com.vehicle.mapper.VehicleViolationMapper;
import com.vehicle.service.VehicleViolationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;

/**
 * 违章管理Service实现类
 */
@Service
public class VehicleViolationServiceImpl extends ServiceImpl<VehicleViolationMapper, VehicleViolation> implements VehicleViolationService {

    @Autowired
    private VehicleViolationMapper violationMapper;

    @Override
    public Result<Object> getPage(Integer pageNum, Integer pageSize, String plateNumber, String driverName, String status, String startDate, String endDate) {
        Page<VehicleViolation> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<VehicleViolation> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(plateNumber), VehicleViolation::getPlateNumber, plateNumber)
               .like(StringUtils.hasText(driverName), VehicleViolation::getDriverName, driverName)
               .eq(StringUtils.hasText(status), VehicleViolation::getStatus, status)
               .ge(StringUtils.hasText(startDate), VehicleViolation::getViolationTime, startDate)
               .le(StringUtils.hasText(endDate), VehicleViolation::getViolationTime, endDate)
               .orderByDesc(VehicleViolation::getCreateTime);
        Page<VehicleViolation> result = violationMapper.selectPage(page, wrapper);
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize()));
    }

    @Override
    public Result<Object> add(VehicleViolation violation) {
        violation.setStatus("未处理");
        violation.setCreateTime(new Date());
        violationMapper.insert(violation);
        return Result.success("新增成功");
    }

    @Override
    public Result<Object> handle(Long id, String handleUser) {
        VehicleViolation violation = violationMapper.selectById(id);
        if (violation == null) return Result.error("记录不存在");
        if ("已处理".equals(violation.getStatus())) return Result.error("该违章已处理，无法重复处理");
        violation.setStatus("已处理");
        violation.setHandleTime(new Date());
        violation.setHandleUser(handleUser);
        violationMapper.updateById(violation);
        return Result.success("处理成功");
    }
}
