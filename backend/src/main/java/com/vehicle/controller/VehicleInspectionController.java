package com.vehicle.controller;

import com.vehicle.annotation.OperLog;
import com.vehicle.common.Result;
import com.vehicle.entity.VehicleInspection;
import com.vehicle.service.VehicleInspectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 年检管理控制器
 */
@RestController
@RequestMapping("/inspection")
public class VehicleInspectionController {

    @Autowired
    private VehicleInspectionService vehicleInspectionService;

    /** 分页查询年检记录 */
    @GetMapping("/page")
    public Result<Object> page(@RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize,
                               @RequestParam(required = false) String plateNumber,
                               @RequestParam(required = false) String result,
                               @RequestParam(required = false) String startDate,
                               @RequestParam(required = false) String endDate) {
        return vehicleInspectionService.getPage(pageNum, pageSize, plateNumber, result, startDate, endDate);
    }

    /** 新增年检记录 */
    @OperLog(module = "年检管理", type = "新增", desc = "新增年检记录")
    @PostMapping
    public Result<Object> add(@RequestBody VehicleInspection inspection) {
        return vehicleInspectionService.add(inspection);
    }

    /** 修改年检记录 */
    @OperLog(module = "年检管理", type = "修改", desc = "修改年检记录")
    @PutMapping
    public Result<Object> update(@RequestBody VehicleInspection inspection) {
        return vehicleInspectionService.update(inspection);
    }

    /** 删除年检记录 */
    @OperLog(module = "年检管理", type = "删除", desc = "删除年检记录")
    @DeleteMapping("/{id}")
    public Result<Object> delete(@PathVariable Long id) {
        return vehicleInspectionService.delete(id);
    }
}
