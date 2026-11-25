package com.vehicle.service;

import com.vehicle.common.Result;

/**
 * 操作日志Service接口
 */
public interface SysLogService {

    Result<Object> getPage(Integer pageNum, Integer pageSize, String operName, String title);

    Result<Object> delete(Long id);

    Result<Object> clean();

    /**
     * 记录操作日志
     * @param operator 操作人
     * @param module 操作模块
     * @param operationType 操作类型
     * @param content 操作内容
     * @param ip IP地址
     */
    void recordLog(String operator, String module, String operationType, String content, String ip);
}
