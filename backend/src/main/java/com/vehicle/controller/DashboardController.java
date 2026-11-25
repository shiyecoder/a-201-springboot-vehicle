package com.vehicle.controller;

import com.vehicle.common.Result;
import com.vehicle.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 仪表盘/首页统计控制器
 */
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /** 获取统计卡片数据 */
    @GetMapping("/statistics")
    public Result<Object> getStatistics() {
        return dashboardService.getStatistics();
    }

    /** 获取费用趋势（近12个月） */
    @GetMapping("/costTrend")
    public Result<Object> getCostTrend() {
        return dashboardService.getCostTrend();
    }

    /** 获取车辆状态分布 */
    @GetMapping("/vehicleStatus")
    public Result<Object> getVehicleStatusDistribution() {
        return dashboardService.getVehicleStatusDistribution();
    }

    /** 获取费用分布 */
    @GetMapping("/costDistribution")
    public Result<Object> getCostDistribution() {
        return dashboardService.getCostDistribution();
    }

    /** 获取部门用车排行 */
    @GetMapping("/deptUsageRank")
    public Result<Object> getDeptUsageRank() {
        return dashboardService.getDeptUsageRank();
    }

    /** 获取违章类型统计 */
    @GetMapping("/violationTypeStats")
    public Result<Object> getViolationTypeStats() {
        return dashboardService.getViolationTypeStats();
    }

    /** 获取月度用车趋势 */
    @GetMapping("/monthlyUsageTrend")
    public Result<Object> getMonthlyUsageTrend() {
        return dashboardService.getMonthlyUsageTrend();
    }
}
