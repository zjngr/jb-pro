package com.heima.springboot.controller;

import cn.hutool.core.io.FileUtil;
import com.heima.springboot.common.Result;
import com.heima.springboot.exception.CustomException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/*
 * 文件上传接口，支持视频文件上传
 */
@RestController
@RequestMapping("/videos")
public class VideoController {
    // 定义视频文件存储的路径
    private static final String videoFilePath = System.getProperty("user.dir") + "/videos/";

    // 视频文件上传
    @PostMapping("/upload")
    public Result uploadVideo(MultipartFile file) {
        // 获取文件的原始名称
        String originalFilename = file.getOriginalFilename();

        // 判断目录是否存在，如果不存在则创建
        if (!FileUtil.isDirectory(videoFilePath)) {
            FileUtil.mkdir(videoFilePath);
        }

        // 为文件名添加唯一标识，防止文件名冲突
        String fileName = System.currentTimeMillis() + "_" + originalFilename;
        String realPath = videoFilePath + fileName;

        // 将文件写入磁盘
        try {
            FileUtil.writeBytes(file.getBytes(), realPath);
        } catch (IOException e) {
            e.printStackTrace();
            throw new CustomException("500", "视频文件上传失败");
        }

        // 返回一个可访问的网络路径，用于视频文件的下载或播放
        String url = "http://localhost:9090/videos/download/" + fileName;
        return Result.success(url);
    }

    // 视频文件下载
    @GetMapping("/download/{fileName}")
    public void downloadVideo(@PathVariable String fileName, HttpServletResponse response) {
        try {
            // 设置响应头，指定文件名编码方式
            response.addHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8));
            response.setContentType("video/mp4"); // 设置视频文件的MIME类型
            // 获取输出流
            OutputStream os = response.getOutputStream();
            String realPath = videoFilePath + fileName; // 获取视频文件的完整路径
            // 读取视频文件的字节数组
            byte[] bytes = FileUtil.readBytes(realPath);
            // 将字节数组写入输出流
            os.write(bytes);
            os.flush();
            os.close();
        } catch (IOException e) {
            e.printStackTrace();
            throw new CustomException("500", "视频文件下载失败");
        }
    }
}