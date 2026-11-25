package com.vehicle.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vehicle.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户Mapper接口
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 根据用户ID查询角色标识列表
     * @param userId 用户ID
     * @return 角色标识列表
     */
    List<String> selectRoleKeysByUserId(@Param("userId") Long userId);

    /**
     * 查询用户详情（包含角色信息）
     * @param userId 用户ID
     * @return 用户信息
     */
    SysUser selectUserWithRoles(@Param("userId") Long userId);
}
