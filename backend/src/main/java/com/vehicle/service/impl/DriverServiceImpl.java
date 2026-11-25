package com.vehicle.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vehicle.common.PageResult;
import com.vehicle.common.Result;
import com.vehicle.entity.Driver;
import com.vehicle.mapper.DriverMapper;
import com.vehicle.service.DriverService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;

/**
 * 驾驶员Service实现类
 */
@Service
public class DriverServiceImpl extends ServiceImpl<DriverMapper, Driver> implements DriverService {

    @Autowired
    private DriverMapper driverMapper;

    @Override
    public Result<Object> getPage(Integer pageNum, Integer pageSize, String name, String licenseType, String status) {
        Page<Driver> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Driver> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(name), Driver::getName, name)
               .eq(StringUtils.hasText(licenseType), Driver::getLicenseType, licenseType)
               .eq(StringUtils.hasText(status), Driver::getStatus, status)
               .orderByDesc(Driver::getCreateTime);
        Page<Driver> result = driverMapper.selectPage(page, wrapper);
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize()));
    }

    @Override
    public Result<Object> getDetail(Long id) {
        Driver driver = driverMapper.selectById(id);
        if (driver == null) return Result.error("驾驶员不存在");
        return Result.success(driver);
    }

    @Override
    public Result<Object> add(Driver driver) {
        driver.setCreateTime(new Date());
        driverMapper.insert(driver);
        return Result.success("新增成功");
    }

    @Override
    public Result<Object> update(Driver driver) {
        driver.setUpdateTime(new Date());
        driverMapper.updateById(driver);
        return Result.success("修改成功");
    }

    @Override
    public Result<Object> delete(Long id) {
        driverMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @Override
    public Result<Object> getActiveDrivers() {
        List<Driver> list = driverMapper.selectList(new LambdaQueryWrapper<Driver>()
                .eq(Driver::getStatus, "在岗").eq(Driver::getDeleted, 0));
        return Result.success(list);
    }
}
