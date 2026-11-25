package com.vehicle.controller;

import com.vehicle.annotation.OperLog;
import com.vehicle.common.Result;
import com.vehicle.entity.Vehicle;
import com.vehicle.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 车辆管理控制器
 */
@RestController
@RequestMapping("/vehicle")
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;

    /** 分页查询车辆列表 */
    @GetMapping("/page")
    public Result<Object> page(@RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize,
                               @RequestParam(required = false) String plateNumber,
                               @RequestParam(required = false) String vehicleType,
                               @RequestParam(required = false) String status,
                               @RequestParam(required = false) String dept) {
        return vehicleService.getPage(pageNum, pageSize, plateNumber, vehicleType, status, dept);
    }

    /** 获取车辆详情 */
    @GetMapping("/{id}")
    public Result<Object> getById(@PathVariable Long id) {
        return vehicleService.getDetail(id);
    }

    /** 新增车辆 */
    @OperLog(module = "车辆管理", type = "新增", desc = "新增车辆")
    @PostMapping
    public Result<Object> add(@RequestBody Vehicle vehicle) {
        return vehicleService.add(vehicle);
    }

    /** 修改车辆 */
    @OperLog(module = "车辆管理", type = "修改", desc = "修改车辆信息")
    @PutMapping
    public Result<Object> update(@RequestBody Vehicle vehicle) {
        return vehicleService.update(vehicle);
    }

    /** 删除车辆 */
    @OperLog(module = "车辆管理", type = "删除", desc = "删除车辆")
    @DeleteMapping("/{id}")
    public Result<Object> delete(@PathVariable Long id) {
        return vehicleService.delete(id);
    }

    /** 车辆报废 */
    @OperLog(module = "车辆管理", type = "修改", desc = "车辆报废")
    @PutMapping("/scrap/{id}")
    public Result<Object> scrap(@PathVariable Long id, @RequestParam(required = false) String scrapReason) {
        return vehicleService.scrap(id, scrapReason);
    }

    /** 获取空闲车辆列表 */
    @GetMapping("/idle")
    public Result<Object> getIdleVehicles() {
        return vehicleService.getIdleVehicles();
    }
}
