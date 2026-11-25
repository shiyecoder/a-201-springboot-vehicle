package com.vehicle.service;

import com.vehicle.common.Result;
import com.vehicle.entity.SysNotice;

/**
 * 系统公告Service接口
 */
public interface SysNoticeService {

    Result<Object> getPage(Integer pageNum, Integer pageSize, String title);

    Result<Object> getById(Long id);

    Result<Object> add(SysNotice notice);

    Result<Object> update(SysNotice notice);

    Result<Object> delete(Long id);
}
