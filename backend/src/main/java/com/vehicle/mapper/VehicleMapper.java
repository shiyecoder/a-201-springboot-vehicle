package com.vehicle.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vehicle.entity.Vehicle;
import org.apache.ibatis.annotations.Mapper;

/**
 * 车辆信息Mapper接口
 */
@Mapper
public interface VehicleMapper extends BaseMapper<Vehicle> {
}
