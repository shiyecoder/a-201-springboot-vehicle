package com.vehicle.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vehicle.entity.VehicleInsurance;
import org.apache.ibatis.annotations.Mapper;

/**
 * 保险记录Mapper接口
 */
@Mapper
public interface VehicleInsuranceMapper extends BaseMapper<VehicleInsurance> {
}
