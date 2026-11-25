package com.vehicle.controller;

import com.vehicle.common.Result;
import com.vehicle.service.SysLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 系统日志控制器
 */
@RestController
@RequestMapping("/sys/log")
public class SysLogController {

    @Autowired
    private SysLogService sysLogService;

    /** 分页查询操作日志 */
    @PreAuthorize("hasRole('admin')")
    @GetMapping("/page")
    public Result<Object> page(@RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize,
                               @RequestParam(required = false) String operName,
                               @RequestParam(required = false) String title) {
        return sysLogService.getPage(pageNum, pageSize, operName, title);
    }

    /** 删除日志 */
    @PreAuthorize("hasRole('admin')")
    @DeleteMapping("/{id}")
    public Result<Object> delete(@PathVariable Long id) {
        return sysLogService.delete(id);
    }

    /** 清空日志 */
    @PreAuthorize("hasRole('admin')")
    @DeleteMapping("/clean")
    public Result<Object> clean() {
        return sysLogService.clean();
    }
}
