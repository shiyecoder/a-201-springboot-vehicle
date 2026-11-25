package com.vehicle.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vehicle.common.PageResult;
import com.vehicle.common.Result;
import com.vehicle.entity.SysDictData;
import com.vehicle.entity.SysDictType;
import com.vehicle.mapper.SysDictDataMapper;
import com.vehicle.mapper.SysDictTypeMapper;
import com.vehicle.service.SysDictService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;

/**
 * 数据字典Service实现类
 */
@Service
public class SysDictServiceImpl implements SysDictService {

    @Autowired
    private SysDictTypeMapper dictTypeMapper;

    @Autowired
    private SysDictDataMapper dictDataMapper;

    @Override
    public Result<Object> getTypePage(Integer pageNum, Integer pageSize, String dictName) {
        Page<SysDictType> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysDictType> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(dictName), SysDictType::getDictName, dictName);
        Page<SysDictType> result = dictTypeMapper.selectPage(page, wrapper);
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize()));
    }

    @Override
    public Result<Object> addType(SysDictType dictType) {
        dictType.setCreateTime(new Date());
        dictTypeMapper.insert(dictType);
        return Result.success("新增成功");
    }

    @Override
    public Result<Object> updateType(SysDictType dictType) {
        dictType.setUpdateTime(new Date());
        dictTypeMapper.updateById(dictType);
        return Result.success("修改成功");
    }

    @Override
    public Result<Object> deleteType(Long id) {
        SysDictType type = dictTypeMapper.selectById(id);
        if (type != null) {
            dictTypeMapper.deleteById(id);
            dictDataMapper.delete(new LambdaQueryWrapper<SysDictData>()
                    .eq(SysDictData::getDictType, type.getDictType()));
        }
        return Result.success("删除成功");
    }

    @Override
    public Result<Object> getDataByType(String dictType) {
        List<SysDictData> list = dictDataMapper.selectList(
                new LambdaQueryWrapper<SysDictData>()
                        .eq(SysDictData::getDictType, dictType)
                        .eq(SysDictData::getStatus, 1)
                        .orderByAsc(SysDictData::getSort));
        return Result.success(list);
    }

    @Override
    public Result<Object> getDataPage(Integer pageNum, Integer pageSize, String dictType) {
        Page<SysDictData> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysDictData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDictData::getDictType, dictType).orderByAsc(SysDictData::getSort);
        Page<SysDictData> result = dictDataMapper.selectPage(page, wrapper);
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize()));
    }

    @Override
    public Result<Object> addData(SysDictData dictData) {
        dictData.setCreateTime(new Date());
        dictDataMapper.insert(dictData);
        return Result.success("新增成功");
    }

    @Override
    public Result<Object> updateData(SysDictData dictData) {
        dictDataMapper.updateById(dictData);
        return Result.success("修改成功");
    }

    @Override
    public Result<Object> deleteData(Long id) {
        dictDataMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
