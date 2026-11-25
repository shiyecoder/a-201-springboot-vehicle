package com.vehicle.controller;

import com.vehicle.annotation.OperLog;
import com.vehicle.common.Result;
import com.vehicle.entity.Driver;
import com.vehicle.service.DriverService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 驾驶员管理控制器
 */
@RestController
@RequestMapping("/driver")
public class DriverController {

    @Autowired
    private DriverService driverService;

    /** 分页查询驾驶员列表 */
    @GetMapping("/page")
    public Result<Object> page(@RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize,
                               @RequestParam(required = false) String name,
                               @RequestParam(required = false) String licenseType,
                               @RequestParam(required = false) String status) {
        return driverService.getPage(pageNum, pageSize, name, licenseType, status);
    }

    /** 获取驾驶员详情 */
    @GetMapping("/{id}")
    public Result<Object> getById(@PathVariable Long id) {
        return driverService.getDetail(id);
    }

    /** 新增驾驶员 */
    @OperLog(module = "驾驶员管理", type = "新增", desc = "新增驾驶员")
    @PostMapping
    public Result<Object> add(@RequestBody Driver driver) {
        return driverService.add(driver);
    }

    /** 修改驾驶员 */
    @OperLog(module = "驾驶员管理", type = "修改", desc = "修改驾驶员信息")
    @PutMapping
    public Result<Object> update(@RequestBody Driver driver) {
        return driverService.update(driver);
    }

    /** 删除驾驶员 */
    @OperLog(module = "驾驶员管理", type = "删除", desc = "删除驾驶员")
    @DeleteMapping("/{id}")
    public Result<Object> delete(@PathVariable Long id) {
        return driverService.delete(id);
    }

    /** 获取可用驾驶员列表 */
    @GetMapping("/active")
    public Result<Object> getActiveDrivers() {
        return driverService.getActiveDrivers();
    }
}
