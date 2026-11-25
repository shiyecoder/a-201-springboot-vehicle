package com.vehicle.controller;

import com.vehicle.annotation.OperLog;
import com.vehicle.common.Result;
import com.vehicle.entity.VehicleApply;
import com.vehicle.service.VehicleApplyService;
import com.vehicle.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 车辆申请控制器
 */
@RestController
@RequestMapping("/apply")
public class VehicleApplyController {

    @Autowired
    private VehicleApplyService vehicleApplyService;

    @Autowired
    private JwtUtils jwtUtils;

    private String extractToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }

    /** 提交用车申请 */
    @OperLog(module = "用车申请", type = "新增", desc = "提交用车申请")
    @PostMapping
    public Result<Object> apply(@RequestBody VehicleApply apply, HttpServletRequest request) {
        String token = extractToken(request);
        if (token == null) return Result.unauthorized("未登录或token已过期");
        Long userId = jwtUtils.getUserIdFromToken(token);
        String username = jwtUtils.getUsernameFromToken(token);
        apply.setApplyUserId(userId);
        apply.setApplyUserName(username);
        return vehicleApplyService.apply(apply);
    }

    /** 查询我的申请 */
    @GetMapping("/my")
    public Result<Object> myApply(@RequestParam(defaultValue = "1") Integer pageNum,
                                  @RequestParam(defaultValue = "10") Integer pageSize,
                                  @RequestParam(required = false) String status,
                                  HttpServletRequest request) {
        String token = extractToken(request);
        if (token == null) return Result.unauthorized("未登录或token已过期");
        Long userId = jwtUtils.getUserIdFromToken(token);
        return vehicleApplyService.getMyApply(pageNum, pageSize, userId, status);
    }

    /** 查询待审批列表 */
    @GetMapping("/pending")
    public Result<Object> pendingList(@RequestParam(defaultValue = "1") Integer pageNum,
                                     @RequestParam(defaultValue = "10") Integer pageSize) {
        return vehicleApplyService.getPendingList(pageNum, pageSize);
    }

    /** 查询已审批列表 */
    @GetMapping("/approved")
    public Result<Object> approvedList(@RequestParam(defaultValue = "1") Integer pageNum,
                                      @RequestParam(defaultValue = "10") Integer pageSize) {
        return vehicleApplyService.getApprovedList(pageNum, pageSize);
    }

    /** 审批通过 */
    @OperLog(module = "用车审批", type = "审批", desc = "审批通过用车申请")
    @PutMapping("/approve/{id}")
    public Result<Object> approve(@PathVariable Long id,
                                  @RequestBody Map<String, Object> params,
                                  HttpServletRequest request) {
        String token = extractToken(request);
        if (token == null) return Result.unauthorized("未登录或token已过期");
        Long approveUserId = jwtUtils.getUserIdFromToken(token);
        String approveUserName = jwtUtils.getUsernameFromToken(token);
        Long vehicleId = Long.valueOf(params.get("vehicleId").toString());
        Long driverId = Long.valueOf(params.get("driverId").toString());
        return vehicleApplyService.approve(id, vehicleId, driverId, approveUserId, approveUserName);
    }

    /** 审批驳回 */
    @OperLog(module = "用车审批", type = "审批", desc = "驳回用车申请")
    @PutMapping("/reject/{id}")
    public Result<Object> reject(@PathVariable Long id,
                                 @RequestBody Map<String, String> params,
                                 HttpServletRequest request) {
        String token = extractToken(request);
        if (token == null) return Result.unauthorized("未登录或token已过期");
        Long approveUserId = jwtUtils.getUserIdFromToken(token);
        String approveUserName = jwtUtils.getUsernameFromToken(token);
        return vehicleApplyService.reject(id, params.get("rejectReason"), approveUserId, approveUserName);
    }

    /** 取消申请 */
    @OperLog(module = "用车申请", type = "修改", desc = "取消用车申请")
    @PutMapping("/cancel/{id}")
    public Result<Object> cancel(@PathVariable Long id) {
        return vehicleApplyService.cancel(id);
    }

    /** 归还车辆 */
    @OperLog(module = "用车管理", type = "修改", desc = "归还车辆")
    @PutMapping("/return/{id}")
    public Result<Object> returnVehicle(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        String actualEndTime = params.get("actualEndTime") != null ? params.get("actualEndTime").toString() : null;
        Double mileage = params.get("mileage") != null ? Double.parseDouble(params.get("mileage").toString()) : 0.0;
        return vehicleApplyService.returnVehicle(id, actualEndTime, mileage);
    }

    /** 分页查询所有申请 */
    @GetMapping("/page")
    public Result<Object> page(@RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize,
                               @RequestParam(required = false) String status,
                               @RequestParam(required = false) String applyUserName) {
        return vehicleApplyService.getPage(pageNum, pageSize, status, applyUserName);
    }
}
