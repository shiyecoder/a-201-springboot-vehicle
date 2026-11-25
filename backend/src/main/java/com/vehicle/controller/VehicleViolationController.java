package com.vehicle.controller;

import com.vehicle.annotation.OperLog;
import com.vehicle.common.Result;
import com.vehicle.entity.VehicleViolation;
import com.vehicle.service.VehicleViolationService;
import com.vehicle.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 违章管理控制器
 */
@RestController
@RequestMapping("/violation")
public class VehicleViolationController {

    @Autowired
    private VehicleViolationService vehicleViolationService;

    @Autowired
    private JwtUtils jwtUtils;

    /** 分页查询违章记录 */
    @GetMapping("/page")
    public Result<Object> page(@RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize,
                               @RequestParam(required = false) String plateNumber,
                               @RequestParam(required = false) String driverName,
                               @RequestParam(required = false) String status,
                               @RequestParam(required = false) String startDate,
                               @RequestParam(required = false) String endDate) {
        return vehicleViolationService.getPage(pageNum, pageSize, plateNumber, driverName, status, startDate, endDate);
    }

    /** 新增违章记录 */
    @OperLog(module = "违章管理", type = "新增", desc = "新增违章记录")
    @PostMapping
    public Result<Object> add(@RequestBody VehicleViolation violation) {
        return vehicleViolationService.add(violation);
    }

    /** 处理违章 */
    @OperLog(module = "违章管理", type = "修改", desc = "处理违章")
    @PutMapping("/handle/{id}")
    public Result<Object> handle(@PathVariable Long id, HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Result.unauthorized("未登录或token已过期");
        }
        String token = authHeader.substring(7);
        String handleUser = jwtUtils.getUsernameFromToken(token);
        return vehicleViolationService.handle(id, handleUser);
    }
}
