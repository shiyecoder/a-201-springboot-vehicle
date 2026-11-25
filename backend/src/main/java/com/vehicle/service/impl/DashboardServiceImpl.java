package com.vehicle.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vehicle.common.Result;
import com.vehicle.entity.*;
import com.vehicle.mapper.*;
import com.vehicle.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据统计Dashboard Service实现类
 * 提供首页图表所需的各类统计数据
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private VehicleMapper vehicleMapper;
    @Autowired
    private VehicleApplyMapper applyMapper;
    @Autowired
    private VehicleRepairMapper repairMapper;
    @Autowired
    private VehicleViolationMapper violationMapper;
    @Autowired
    private VehicleInsuranceMapper insuranceMapper;
    @Autowired
    private VehicleInspectionMapper inspectionMapper;
    @Autowired
    private DriverMapper driverMapper;
    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 获取首页统计卡片数据
     */
    @Override
    public Result<Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        // 车辆总数
        Long vehicleTotal = vehicleMapper.selectCount(new LambdaQueryWrapper<Vehicle>().eq(Vehicle::getDeleted, 0));
        stats.put("vehicleTotal", vehicleTotal);

        // 驾驶员总数
        Long driverTotal = driverMapper.selectCount(new LambdaQueryWrapper<Driver>().eq(Driver::getDeleted, 0));
        stats.put("driverTotal", driverTotal);

        // 本月用车次数
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        Date monthStart = cal.getTime();
        Long monthUsageCount = applyMapper.selectCount(new LambdaQueryWrapper<VehicleApply>()
                .ge(VehicleApply::getApplyTime, monthStart)
                .ne(VehicleApply::getStatus, "已取消"));
        stats.put("monthUsageCount", monthUsageCount);

        // 待审批数量
        Long pendingCount = applyMapper.selectCount(new LambdaQueryWrapper<VehicleApply>()
                .eq(VehicleApply::getStatus, "待审批"));
        stats.put("pendingCount", pendingCount);

        // 本月维修费用
        List<VehicleRepair> monthRepairs = repairMapper.selectList(new LambdaQueryWrapper<VehicleRepair>()
                .ge(VehicleRepair::getRepairDate, monthStart).eq(VehicleRepair::getStatus, "已完成"));
        BigDecimal monthRepairCost = monthRepairs.stream()
                .map(r -> r.getActualCost() != null ? r.getActualCost() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("monthRepairCost", monthRepairCost);

        // 本月违章罚款
        List<VehicleViolation> monthViolations = violationMapper.selectList(new LambdaQueryWrapper<VehicleViolation>()
                .ge(VehicleViolation::getViolationTime, monthStart));
        BigDecimal monthFineCost = monthViolations.stream()
                .map(v -> v.getFineAmount() != null ? v.getFineAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("monthFineCost", monthFineCost);

        return Result.success(stats);
    }

    /**
     * 获取近12个月费用趋势（折线图数据）
     */
    @Override
    public Result<Object> getCostTrend() {
        List<Map<String, Object>> trendData = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");

        for (int i = 11; i >= 0; i--) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.MONTH, -i);
            cal.set(Calendar.DAY_OF_MONTH, 1);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            Date start = cal.getTime();
            String month = sdf.format(start);

            cal.add(Calendar.MONTH, 1);
            Date end = cal.getTime();

            // 维修费用
            List<VehicleRepair> repairs = repairMapper.selectList(new LambdaQueryWrapper<VehicleRepair>()
                    .ge(VehicleRepair::getRepairDate, start).lt(VehicleRepair::getRepairDate, end)
                    .eq(VehicleRepair::getStatus, "已完成"));
            BigDecimal repairCost = repairs.stream()
                    .map(r -> r.getActualCost() != null ? r.getActualCost() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 违章罚款
            List<VehicleViolation> violations = violationMapper.selectList(new LambdaQueryWrapper<VehicleViolation>()
                    .ge(VehicleViolation::getViolationTime, start).lt(VehicleViolation::getViolationTime, end));
            BigDecimal fineCost = violations.stream()
                    .map(v -> v.getFineAmount() != null ? v.getFineAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 保险费用
            List<VehicleInsurance> insurances = insuranceMapper.selectList(new LambdaQueryWrapper<VehicleInsurance>()
                    .ge(VehicleInsurance::getStartDate, start).lt(VehicleInsurance::getStartDate, end));
            BigDecimal insuranceCost = insurances.stream()
                    .map(ins -> ins.getPremium() != null ? ins.getPremium() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            Map<String, Object> item = new HashMap<>();
            item.put("month", month);
            item.put("repairCost", repairCost);
            item.put("fineCost", fineCost);
            item.put("insuranceCost", insuranceCost);
            trendData.add(item);
        }

        return Result.success(trendData);
    }

    /**
     * 车辆状态分布（饼图数据）
     */
    @Override
    public Result<Object> getVehicleStatusDistribution() {
        List<Vehicle> vehicles = vehicleMapper.selectList(new LambdaQueryWrapper<Vehicle>().eq(Vehicle::getDeleted, 0));
        Map<String, Long> distribution = vehicles.stream()
                .collect(Collectors.groupingBy(Vehicle::getStatus, Collectors.counting()));

        List<Map<String, Object>> result = new ArrayList<>();
        distribution.forEach((status, count) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("name", status);
            item.put("value", count);
            result.add(item);
        });
        return Result.success(result);
    }

    /**
     * 各类型费用占比（饼图数据）
     */
    @Override
    public Result<Object> getCostDistribution() {
        // 维修费用总计
        List<VehicleRepair> allRepairs = repairMapper.selectList(new LambdaQueryWrapper<VehicleRepair>()
                .eq(VehicleRepair::getStatus, "已完成"));
        BigDecimal totalRepair = allRepairs.stream()
                .map(r -> r.getActualCost() != null ? r.getActualCost() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 违章罚款总计
        List<VehicleViolation> allViolations = violationMapper.selectList(null);
        BigDecimal totalFine = allViolations.stream()
                .map(v -> v.getFineAmount() != null ? v.getFineAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 保险费用总计
        List<VehicleInsurance> allInsurances = insuranceMapper.selectList(null);
        BigDecimal totalInsurance = allInsurances.stream()
                .map(i -> i.getPremium() != null ? i.getPremium() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 年检费用总计
        List<VehicleInspection> allInspections = inspectionMapper.selectList(null);
        BigDecimal totalInspection = allInspections.stream()
                .map(i -> i.getCost() != null ? i.getCost() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Map<String, Object>> result = new ArrayList<>();
        result.add(createCostItem("维修保养", totalRepair));
        result.add(createCostItem("违章罚款", totalFine));
        result.add(createCostItem("保险费用", totalInsurance));
        result.add(createCostItem("年检费用", totalInspection));
        return Result.success(result);
    }

    /**
     * 各部门用车次数排行（柱状图数据）
     */
    @Override
    public Result<Object> getDeptUsageRank() {
        List<VehicleApply> allApplies = applyMapper.selectList(new LambdaQueryWrapper<VehicleApply>()
                .ne(VehicleApply::getStatus, "已取消"));

        // 查询所有用户，构建userId->dept映射
        List<SysUser> allUsers = sysUserMapper.selectList(new LambdaQueryWrapper<SysUser>().eq(SysUser::getDeleted, 0));
        Map<Long, String> userDeptMap = new HashMap<>();
        for (SysUser user : allUsers) {
            userDeptMap.put(user.getId(), StringUtils.hasText(user.getDept()) ? user.getDept() : "其他");
        }

        Map<String, Long> deptCount = new HashMap<>();
        for (VehicleApply apply : allApplies) {
            String dept = userDeptMap.getOrDefault(apply.getApplyUserId(), "其他");
            deptCount.merge(dept, 1L, Long::sum);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        deptCount.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .forEach(entry -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("dept", entry.getKey());
                    item.put("count", entry.getValue());
                    result.add(item);
                });
        return Result.success(result);
    }

    /**
     * 违章类型统计（饼图数据）
     */
    @Override
    public Result<Object> getViolationTypeStats() {
        List<VehicleViolation> violations = violationMapper.selectList(null);
        Map<String, Long> typeCount = violations.stream()
                .collect(Collectors.groupingBy(VehicleViolation::getViolationType, Collectors.counting()));

        List<Map<String, Object>> result = new ArrayList<>();
        typeCount.forEach((type, count) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("name", type);
            item.put("value", count);
            result.add(item);
        });
        return Result.success(result);
    }

    /**
     * 月度用车趋势（柱状图数据）
     */
    @Override
    public Result<Object> getMonthlyUsageTrend() {
        List<Map<String, Object>> trendData = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");

        for (int i = 11; i >= 0; i--) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.MONTH, -i);
            cal.set(Calendar.DAY_OF_MONTH, 1);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            Date start = cal.getTime();
            String month = sdf.format(start);

            cal.add(Calendar.MONTH, 1);
            Date end = cal.getTime();

            Long count = applyMapper.selectCount(new LambdaQueryWrapper<VehicleApply>()
                    .ge(VehicleApply::getApplyTime, start).lt(VehicleApply::getApplyTime, end)
                    .ne(VehicleApply::getStatus, "已取消"));

            Map<String, Object> item = new HashMap<>();
            item.put("month", month);
            item.put("count", count);
            trendData.add(item);
        }
        return Result.success(trendData);
    }

    private Map<String, Object> createCostItem(String name, BigDecimal value) {
        Map<String, Object> item = new HashMap<>();
        item.put("name", name);
        item.put("value", value);
        return item;
    }
}
