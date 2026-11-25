package com.vehicle.service;

import com.vehicle.common.Result;

/**
 * 数据统计Dashboard Service接口
 */
public interface DashboardService {

    /** 获取首页统计数据 */
    Result<Object> getStatistics();

    /** 获取近12个月费用趋势 */
    Result<Object> getCostTrend();

    /** 获取车辆状态分布 */
    Result<Object> getVehicleStatusDistribution();

    /** 获取各类费用占比 */
    Result<Object> getCostDistribution();

    /** 获取各部门用车次数排行 */
    Result<Object> getDeptUsageRank();

    /** 获取违章类型统计 */
    Result<Object> getViolationTypeStats();

    /** 获取月度用车趋势 */
    Result<Object> getMonthlyUsageTrend();
}
