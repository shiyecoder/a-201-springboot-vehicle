package com.vehicle.controller;

import com.vehicle.annotation.OperLog;
import com.vehicle.common.Result;
import com.vehicle.entity.VehicleInsurance;
import com.vehicle.service.VehicleInsuranceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 保险管理控制器
 */
@RestController
@RequestMapping("/insurance")
public class VehicleInsuranceController {

    @Autowired
    private VehicleInsuranceService vehicleInsuranceService;

    /** 分页查询保险记录 */
    @GetMapping("/page")
    public Result<Object> page(@RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize,
                               @RequestParam(required = false) String plateNumber,
                               @RequestParam(required = false) String insuranceType,
                               @RequestParam(required = false) String status) {
        return vehicleInsuranceService.getPage(pageNum, pageSize, plateNumber, insuranceType, status);
    }

    /** 新增保险记录 */
    @OperLog(module = "保险管理", type = "新增", desc = "新增保险记录")
    @PostMapping
    public Result<Object> add(@RequestBody VehicleInsurance insurance) {
        return vehicleInsuranceService.add(insurance);
    }

    /** 修改保险记录 */
    @OperLog(module = "保险管理", type = "修改", desc = "修改保险记录")
    @PutMapping
    public Result<Object> update(@RequestBody VehicleInsurance insurance) {
        return vehicleInsuranceService.update(insurance);
    }

    /** 删除保险记录 */
    @OperLog(module = "保险管理", type = "删除", desc = "删除保险记录")
    @DeleteMapping("/{id}")
    public Result<Object> delete(@PathVariable Long id) {
        return vehicleInsuranceService.delete(id);
    }
}
