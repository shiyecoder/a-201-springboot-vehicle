package com.vehicle.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vehicle.entity.VehicleViolation;
import org.apache.ibatis.annotations.Mapper;

/**
 * 违章记录Mapper接口
 */
@Mapper
public interface VehicleViolationMapper extends BaseMapper<VehicleViolation> {
}
