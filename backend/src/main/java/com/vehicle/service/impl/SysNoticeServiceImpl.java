package com.vehicle.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vehicle.common.PageResult;
import com.vehicle.common.Result;
import com.vehicle.entity.SysNotice;
import com.vehicle.mapper.SysNoticeMapper;
import com.vehicle.service.SysNoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;

/**
 * 系统公告Service实现类
 */
@Service
public class SysNoticeServiceImpl implements SysNoticeService {

    @Autowired
    private SysNoticeMapper sysNoticeMapper;

    @Override
    public Result<Object> getPage(Integer pageNum, Integer pageSize, String title) {
        Page<SysNotice> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysNotice> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(title), SysNotice::getTitle, title);
        wrapper.orderByDesc(SysNotice::getCreateTime);
        Page<SysNotice> result = sysNoticeMapper.selectPage(page, wrapper);
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize()));
    }

    @Override
    public Result<Object> getById(Long id) {
        return Result.success(sysNoticeMapper.selectById(id));
    }

    @Override
    public Result<Object> add(SysNotice notice) {
        notice.setCreateTime(new Date());
        sysNoticeMapper.insert(notice);
        return Result.success("新增成功");
    }

    @Override
    public Result<Object> update(SysNotice notice) {
        notice.setUpdateTime(new Date());
        sysNoticeMapper.updateById(notice);
        return Result.success("修改成功");
    }

    @Override
    public Result<Object> delete(Long id) {
        sysNoticeMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
