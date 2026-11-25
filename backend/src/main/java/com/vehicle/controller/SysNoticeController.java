package com.vehicle.controller;

import com.vehicle.annotation.OperLog;
import com.vehicle.common.Result;
import com.vehicle.entity.SysNotice;
import com.vehicle.service.SysNoticeService;
import com.vehicle.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 系统公告控制器
 */
@RestController
@RequestMapping("/sys/notice")
public class SysNoticeController {

    @Autowired
    private SysNoticeService sysNoticeService;

    @Autowired
    private JwtUtils jwtUtils;

    /** 分页查询公告 */
    @GetMapping("/page")
    public Result<Object> page(@RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize,
                               @RequestParam(required = false) String title) {
        return sysNoticeService.getPage(pageNum, pageSize, title);
    }

    /** 获取公告详情 */
    @GetMapping("/{id}")
    public Result<Object> getById(@PathVariable Long id) {
        return sysNoticeService.getById(id);
    }

    /** 新增公告 */
    @OperLog(module = "系统公告", type = "新增", desc = "发布公告")
    @PostMapping
    public Result<Object> add(@RequestBody SysNotice notice, HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Result.unauthorized("未登录或token已过期");
        }
        String token = authHeader.substring(7);
        String username = jwtUtils.getUsernameFromToken(token);
        notice.setPublisher(username);
        return sysNoticeService.add(notice);
    }

    /** 修改公告 */
    @OperLog(module = "系统公告", type = "修改", desc = "修改公告")
    @PutMapping
    public Result<Object> update(@RequestBody SysNotice notice) {
        return sysNoticeService.update(notice);
    }

    /** 删除公告 */
    @OperLog(module = "系统公告", type = "删除", desc = "删除公告")
    @DeleteMapping("/{id}")
    public Result<Object> delete(@PathVariable Long id) {
        return sysNoticeService.delete(id);
    }
}
