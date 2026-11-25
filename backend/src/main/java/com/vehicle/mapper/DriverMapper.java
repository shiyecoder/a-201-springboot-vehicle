package com.vehicle.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vehicle.entity.Driver;
import org.apache.ibatis.annotations.Mapper;

/**
 * 驾驶员Mapper接口
 */
@Mapper
public interface DriverMapper extends BaseMapper<Driver> {
}
