package com.vehicle.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vehicle.common.PageResult;
import com.vehicle.common.Result;
import com.vehicle.entity.SysLog;
import com.vehicle.mapper.SysLogMapper;
import com.vehicle.service.SysLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;

/**
 * 操作日志Service实现类
 */
@Service
public class SysLogServiceImpl implements SysLogService {

    @Autowired
    private SysLogMapper sysLogMapper;

    @Override
    public Result<Object> getPage(Integer pageNum, Integer pageSize, String operName, String title) {
        Page<SysLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(operName), SysLog::getOperator, operName);
        wrapper.like(StringUtils.hasText(title), SysLog::getModule, title);
        wrapper.orderByDesc(SysLog::getOperationTime);
        Page<SysLog> result = sysLogMapper.selectPage(page, wrapper);
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize()));
    }

    @Override
    public Result<Object> delete(Long id) {
        sysLogMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @Override
    public Result<Object> clean() {
        sysLogMapper.delete(new LambdaQueryWrapper<>());
        return Result.success("清空成功");
    }

    @Override
    public void recordLog(String operator, String module, String operationType, String content, String ip) {
        SysLog log = new SysLog();
        log.setOperator(operator);
        log.setModule(module);
        log.setOperationType(operationType);
        log.setContent(content);
        log.setIp(ip);
        log.setOperationTime(new Date());
        log.setCreateTime(new Date());
        sysLogMapper.insert(log);
    }
}
