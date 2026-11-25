package com.vehicle.controller;

import com.vehicle.annotation.OperLog;
import com.vehicle.common.Result;
import com.vehicle.entity.VehicleRepair;
import com.vehicle.service.VehicleRepairService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 车辆维修控制器
 */
@RestController
@RequestMapping("/repair")
public class VehicleRepairController {

    @Autowired
    private VehicleRepairService vehicleRepairService;

    /** 分页查询维修记录 */
    @GetMapping("/page")
    public Result<Object> page(@RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize,
                               @RequestParam(required = false) String plateNumber,
                               @RequestParam(required = false) String repairType,
                               @RequestParam(required = false) String startDate,
                               @RequestParam(required = false) String endDate) {
        return vehicleRepairService.getPage(pageNum, pageSize, plateNumber, repairType, startDate, endDate);
    }

    /** 获取维修记录详情 */
    @GetMapping("/{id}")
    public Result<Object> getById(@PathVariable Long id) {
        return vehicleRepairService.getDetail(id);
    }

    /** 新增维修记录 */
    @OperLog(module = "维修管理", type = "新增", desc = "新增维修记录")
    @PostMapping
    public Result<Object> add(@RequestBody VehicleRepair repair) {
        return vehicleRepairService.add(repair);
    }

    /** 完成维修 */
    @OperLog(module = "维修管理", type = "修改", desc = "完成维修")
    @PutMapping("/complete/{id}")
    public Result<Object> complete(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        String actualFinishDate = params.get("actualFinishDate") != null ? params.get("actualFinishDate").toString() : null;
        Double actualCost = params.get("actualCost") != null ? Double.parseDouble(params.get("actualCost").toString()) : null;
        return vehicleRepairService.complete(id, actualFinishDate, actualCost);
    }
}
