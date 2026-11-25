package com.vehicle.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vehicle.common.PageResult;
import com.vehicle.common.Result;
import com.vehicle.entity.VehicleInspection;
import com.vehicle.mapper.VehicleInspectionMapper;
import com.vehicle.service.VehicleInspectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;

/**
 * 年检管理Service实现类
 */
@Service
public class VehicleInspectionServiceImpl extends ServiceImpl<VehicleInspectionMapper, VehicleInspection> implements VehicleInspectionService {

    @Autowired
    private VehicleInspectionMapper inspectionMapper;

    @Override
    public Result<Object> getPage(Integer pageNum, Integer pageSize, String plateNumber, String result, String startDate, String endDate) {
        Page<VehicleInspection> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<VehicleInspection> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(plateNumber), VehicleInspection::getPlateNumber, plateNumber)
               .eq(StringUtils.hasText(result), VehicleInspection::getResult, result)
               .ge(StringUtils.hasText(startDate), VehicleInspection::getInspectionDate, startDate)
               .le(StringUtils.hasText(endDate), VehicleInspection::getInspectionDate, endDate)
               .orderByDesc(VehicleInspection::getInspectionDate);
        Page<VehicleInspection> resultPage = inspectionMapper.selectPage(page, wrapper);
        return Result.success(new PageResult<>(resultPage.getTotal(), resultPage.getRecords(), resultPage.getCurrent(), resultPage.getSize()));
    }

    @Override
    public Result<Object> add(VehicleInspection inspection) {
        inspection.setCreateTime(new Date());
        inspectionMapper.insert(inspection);
        return Result.success("新增成功");
    }

    @Override
    public Result<Object> update(VehicleInspection inspection) {
        inspection.setUpdateTime(new Date());
        inspectionMapper.updateById(inspection);
        return Result.success("修改成功");
    }

    @Override
    public Result<Object> delete(Long id) {
        inspectionMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
