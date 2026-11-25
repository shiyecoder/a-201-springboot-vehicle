package com.vehicle.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vehicle.entity.VehicleInspection;
import org.apache.ibatis.annotations.Mapper;

/**
 * 年检记录Mapper接口
 */
@Mapper
public interface VehicleInspectionMapper extends BaseMapper<VehicleInspection> {
}
