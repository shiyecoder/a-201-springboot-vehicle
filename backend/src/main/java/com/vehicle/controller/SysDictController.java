package com.vehicle.controller;

import com.vehicle.annotation.OperLog;
import com.vehicle.common.Result;
import com.vehicle.entity.SysDictData;
import com.vehicle.entity.SysDictType;
import com.vehicle.service.SysDictService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 数据字典控制器
 */
@RestController
@RequestMapping("/sys/dict")
public class SysDictController {

    @Autowired
    private SysDictService sysDictService;

    /** 分页查询字典类型 */
    @GetMapping("/type/page")
    public Result<Object> typePage(@RequestParam(defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   @RequestParam(required = false) String dictName) {
        return sysDictService.getTypePage(pageNum, pageSize, dictName);
    }

    /** 新增字典类型 */
    @PreAuthorize("hasRole('admin')")
    @OperLog(module = "字典管理", type = "新增", desc = "新增字典类型")
    @PostMapping("/type")
    public Result<Object> addType(@RequestBody SysDictType dictType) {
        return sysDictService.addType(dictType);
    }

    /** 修改字典类型 */
    @PreAuthorize("hasRole('admin')")
    @OperLog(module = "字典管理", type = "修改", desc = "修改字典类型")
    @PutMapping("/type")
    public Result<Object> updateType(@RequestBody SysDictType dictType) {
        return sysDictService.updateType(dictType);
    }

    /** 删除字典类型 */
    @PreAuthorize("hasRole('admin')")
    @OperLog(module = "字典管理", type = "删除", desc = "删除字典类型")
    @DeleteMapping("/type/{id}")
    public Result<Object> deleteType(@PathVariable Long id) {
        return sysDictService.deleteType(id);
    }

    /** 根据字典类型查询字典数据 */
    @GetMapping("/data/{dictType}")
    public Result<Object> getDataByType(@PathVariable String dictType) {
        return sysDictService.getDataByType(dictType);
    }

    /** 分页查询字典数据 */
    @GetMapping("/data/page")
    public Result<Object> dataPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   @RequestParam String dictType) {
        return sysDictService.getDataPage(pageNum, pageSize, dictType);
    }

    /** 新增字典数据 */
    @PreAuthorize("hasRole('admin')")
    @OperLog(module = "字典管理", type = "新增", desc = "新增字典数据")
    @PostMapping("/data")
    public Result<Object> addData(@RequestBody SysDictData dictData) {
        return sysDictService.addData(dictData);
    }

    /** 修改字典数据 */
    @PreAuthorize("hasRole('admin')")
    @OperLog(module = "字典管理", type = "修改", desc = "修改字典数据")
    @PutMapping("/data")
    public Result<Object> updateData(@RequestBody SysDictData dictData) {
        return sysDictService.updateData(dictData);
    }

    /** 删除字典数据 */
    @PreAuthorize("hasRole('admin')")
    @OperLog(module = "字典管理", type = "删除", desc = "删除字典数据")
    @DeleteMapping("/data/{id}")
    public Result<Object> deleteData(@PathVariable Long id) {
        return sysDictService.deleteData(id);
    }
}
