package com.vehicle.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vehicle.common.PageResult;
import com.vehicle.common.Result;
import com.vehicle.entity.VehicleInsurance;
import com.vehicle.mapper.VehicleInsuranceMapper;
import com.vehicle.service.VehicleInsuranceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 保险管理Service实现类
 */
@Service
public class VehicleInsuranceServiceImpl extends ServiceImpl<VehicleInsuranceMapper, VehicleInsurance> implements VehicleInsuranceService {

    @Autowired
    private VehicleInsuranceMapper insuranceMapper;

    @Override
    public Result<Object> getPage(Integer pageNum, Integer pageSize, String plateNumber, String insuranceType, String status) {
        LambdaQueryWrapper<VehicleInsurance> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(plateNumber), VehicleInsurance::getPlateNumber, plateNumber)
               .eq(StringUtils.hasText(insuranceType), VehicleInsurance::getInsuranceType, insuranceType)
               .orderByDesc(VehicleInsurance::getEndDate);

        Date now = new Date();
        Calendar cal = Calendar.getInstance();
        cal.setTime(now);
        cal.add(Calendar.DAY_OF_MONTH, 30);
        Date threshold = cal.getTime();

        if (StringUtils.hasText(status)) {
            List<VehicleInsurance> allRecords = insuranceMapper.selectList(wrapper);
            for (VehicleInsurance ins : allRecords) {
                computeInsuranceStatus(ins, now, threshold);
            }
            List<VehicleInsurance> filtered = allRecords.stream()
                    .filter(ins -> status.equals(ins.getStatus()))
                    .collect(java.util.stream.Collectors.toList());
            int total = filtered.size();
            int fromIndex = Math.min((pageNum - 1) * pageSize, total);
            int toIndex = Math.min(fromIndex + pageSize, total);
            List<VehicleInsurance> pageRecords = filtered.subList(fromIndex, toIndex);
            return Result.success(new PageResult<>((long) total, pageRecords, (long) pageNum, (long) pageSize));
        }

        Page<VehicleInsurance> page = new Page<>(pageNum, pageSize);
        Page<VehicleInsurance> result = insuranceMapper.selectPage(page, wrapper);
        for (VehicleInsurance ins : result.getRecords()) {
            computeInsuranceStatus(ins, now, threshold);
        }
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize()));
    }

    private void computeInsuranceStatus(VehicleInsurance ins, Date now, Date threshold) {
        if (ins.getEndDate() != null) {
            if (ins.getEndDate().before(now)) {
                ins.setStatus("已过期");
            } else if (ins.getEndDate().before(threshold)) {
                ins.setStatus("即将到期");
            } else {
                ins.setStatus("有效");
            }
        }
    }

    @Override
    public Result<Object> add(VehicleInsurance insurance) {
        insurance.setStatus("有效");
        insurance.setCreateTime(new Date());
        insuranceMapper.insert(insurance);
        return Result.success("新增成功");
    }

    @Override
    public Result<Object> update(VehicleInsurance insurance) {
        insurance.setUpdateTime(new Date());
        insuranceMapper.updateById(insurance);
        return Result.success("修改成功");
    }

    @Override
    public Result<Object> delete(Long id) {
        insuranceMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
