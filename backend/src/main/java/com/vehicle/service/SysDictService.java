package com.vehicle.service;

import com.vehicle.common.PageResult;
import com.vehicle.common.Result;
import com.vehicle.entity.SysDictData;
import com.vehicle.entity.SysDictType;

import java.util.List;

/**
 * 数据字典Service接口
 */
public interface SysDictService {

    Result<Object> getTypePage(Integer pageNum, Integer pageSize, String dictName);

    Result<Object> addType(SysDictType dictType);

    Result<Object> updateType(SysDictType dictType);

    Result<Object> deleteType(Long id);

    Result<Object> getDataByType(String dictType);

    Result<Object> getDataPage(Integer pageNum, Integer pageSize, String dictType);

    Result<Object> addData(SysDictData dictData);

    Result<Object> updateData(SysDictData dictData);

    Result<Object> deleteData(Long id);
}
