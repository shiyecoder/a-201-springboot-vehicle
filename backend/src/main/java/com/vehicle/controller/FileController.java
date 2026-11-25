package com.vehicle.controller;

import com.vehicle.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * 文件上传控制器 - 处理图片和文件上传
 * 文件保存到D盘根目录下的vehicle_uploads文件夹
 */
@RestController
@RequestMapping("/file")
public class FileController {

    /** 文件上传路径 */
    @Value("${file.upload.path}")
    private String uploadPath;

    /**
     * 单文件上传
     * @param file 上传的文件
     * @return 文件访问路径
     */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }

        // 按日期创建子目录
        String datePath = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
        String dirPath = uploadPath + datePath;
        File dir = new File(dirPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 生成唯一文件名
        String originalName = file.getOriginalFilename();
        String ext = originalName != null && originalName.contains(".")
                ? originalName.substring(originalName.lastIndexOf(".")) : ".jpg";
        String fileName = UUID.randomUUID().toString().replace("-", "") + ext;

        // 保存文件
        try {
            File dest = new File(dirPath + "/" + fileName);
            file.transferTo(dest);
            // 返回可访问的URL路径
            String url = "/upload/" + datePath + "/" + fileName;
            return Result.success("上传成功", url);
        } catch (IOException e) {
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }
}
