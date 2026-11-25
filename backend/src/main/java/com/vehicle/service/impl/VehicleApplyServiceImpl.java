package com.vehicle.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vehicle.common.PageResult;
import com.vehicle.common.Result;
import com.vehicle.entity.Driver;
import com.vehicle.entity.Vehicle;
import com.vehicle.entity.VehicleApply;
import com.vehicle.mapper.DriverMapper;
import com.vehicle.mapper.VehicleApplyMapper;
import com.vehicle.mapper.VehicleMapper;
import com.vehicle.service.VehicleApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 用车申请Service实现类
 */
@Service
public class VehicleApplyServiceImpl extends ServiceImpl<VehicleApplyMapper, VehicleApply> implements VehicleApplyService {

    @Autowired
    private VehicleApplyMapper applyMapper;

    @Autowired
    private VehicleMapper vehicleMapper;

    @Autowired
    private DriverMapper driverMapper;

    @Override
    public Result<Object> getPage(Integer pageNum, Integer pageSize, String status, String applyUserName) {
        Page<VehicleApply> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<VehicleApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(status), VehicleApply::getStatus, status)
               .like(StringUtils.hasText(applyUserName), VehicleApply::getApplyUserName, applyUserName)
               .orderByDesc(VehicleApply::getApplyTime);
        Page<VehicleApply> result = applyMapper.selectPage(page, wrapper);
        // 填充关联信息
        result.getRecords().forEach(this::fillApplyInfo);
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize()));
    }

    @Override
    public Result<Object> getMyApply(Integer pageNum, Integer pageSize, Long userId, String status) {
        Page<VehicleApply> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<VehicleApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VehicleApply::getApplyUserId, userId)
               .eq(StringUtils.hasText(status), VehicleApply::getStatus, status)
               .orderByDesc(VehicleApply::getApplyTime);
        Page<VehicleApply> result = applyMapper.selectPage(page, wrapper);
        result.getRecords().forEach(this::fillApplyInfo);
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize()));
    }

    @Override
    public Result<Object> getPendingList(Integer pageNum, Integer pageSize) {
        Page<VehicleApply> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<VehicleApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VehicleApply::getStatus, "待审批").orderByAsc(VehicleApply::getApplyTime);
        Page<VehicleApply> result = applyMapper.selectPage(page, wrapper);
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize()));
    }

    @Override
    public Result<Object> getApprovedList(Integer pageNum, Integer pageSize) {
        Page<VehicleApply> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<VehicleApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(VehicleApply::getStatus, "待审批")
               .ne(VehicleApply::getStatus, "已取消")
               .orderByDesc(VehicleApply::getApproveTime);
        Page<VehicleApply> result = applyMapper.selectPage(page, wrapper);
        result.getRecords().forEach(this::fillApplyInfo);
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize()));
    }

    @Override
    public Result<Object> apply(VehicleApply apply) {
        apply.setStatus("待审批");
        apply.setApplyTime(new Date());
        apply.setCreateTime(new Date());
        applyMapper.insert(apply);
        return Result.success("申请提交成功");
    }

    @Override
    @Transactional
    public Result<Object> approve(Long id, Long vehicleId, Long driverId, Long approveUserId, String approveUserName) {
        VehicleApply apply = applyMapper.selectById(id);
        if (apply == null) return Result.error("申请不存在");
        if (!"待审批".equals(apply.getStatus())) return Result.error("该申请已处理");

        Vehicle vehicle = vehicleMapper.selectById(vehicleId);
        if (vehicle == null) return Result.error("车辆不存在");
        if (!"空闲".equals(vehicle.getStatus())) return Result.error("该车辆当前不可用，请选择其他空闲车辆");

        Driver driver = driverMapper.selectById(driverId);
        if (driver == null) return Result.error("驾驶员不存在");
        if (!"在岗".equals(driver.getStatus())) return Result.error("该驾驶员当前不可用，请选择其他在岗驾驶员");

        apply.setStatus("已通过");
        apply.setVehicleId(vehicleId);
        apply.setDriverId(driverId);
        apply.setApproveUserId(approveUserId);
        apply.setApproveUserName(approveUserName);
        apply.setApproveTime(new Date());
        applyMapper.updateById(apply);

        vehicle.setStatus("出车中");
        vehicleMapper.updateById(vehicle);

        driver.setStatus("出车中");
        driverMapper.updateById(driver);

        return Result.success("审批通过");
    }

    @Override
    public Result<Object> reject(Long id, String rejectReason, Long approveUserId, String approveUserName) {
        VehicleApply apply = applyMapper.selectById(id);
        if (apply == null) return Result.error("申请不存在");
        if (!"待审批".equals(apply.getStatus())) return Result.error("该申请已处理");

        apply.setStatus("已驳回");
        apply.setRejectReason(rejectReason);
        apply.setApproveUserId(approveUserId);
        apply.setApproveUserName(approveUserName);
        apply.setApproveTime(new Date());
        applyMapper.updateById(apply);
        return Result.success("已驳回");
    }

    @Override
    public Result<Object> cancel(Long id) {
        VehicleApply apply = applyMapper.selectById(id);
        if (apply == null) return Result.error("申请不存在");
        if (!"待审批".equals(apply.getStatus())) return Result.error("只能取消待审批的申请");
        apply.setStatus("已取消");
        applyMapper.updateById(apply);
        return Result.success("已取消");
    }

    @Override
    @Transactional
    public Result<Object> returnVehicle(Long id, String actualEndTime, Double mileage) {
        VehicleApply apply = applyMapper.selectById(id);
        if (apply == null) return Result.error("申请不存在");
        if (!"已通过".equals(apply.getStatus())) return Result.error("该申请状态不允许归还");

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            apply.setActualEndTime(sdf.parse(actualEndTime));
        } catch (ParseException e) {
            apply.setActualEndTime(new Date());
        }
        apply.setMileage(BigDecimal.valueOf(mileage));
        apply.setStatus("已完成");
        applyMapper.updateById(apply);

        // 恢复车辆状态
        if (apply.getVehicleId() != null) {
            Vehicle vehicle = new Vehicle();
            vehicle.setId(apply.getVehicleId());
            vehicle.setStatus("空闲");
            vehicleMapper.updateById(vehicle);
        }

        // 恢复驾驶员状态
        if (apply.getDriverId() != null) {
            Driver driver = new Driver();
            driver.setId(apply.getDriverId());
            driver.setStatus("在岗");
            driverMapper.updateById(driver);
        }

        return Result.success("归还成功");
    }

    /**
     * 填充申请记录的关联信息（车牌号、驾驶员姓名）
     */
    private void fillApplyInfo(VehicleApply apply) {
        if (apply.getVehicleId() != null) {
            Vehicle v = vehicleMapper.selectById(apply.getVehicleId());
            if (v != null) apply.setPlateNumber(v.getPlateNumber());
        }
        if (apply.getDriverId() != null) {
            Driver d = driverMapper.selectById(apply.getDriverId());
            if (d != null) apply.setDriverName(d.getName());
        }
    }
}
