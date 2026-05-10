package com.heima.springboot.controller;

import cn.hutool.core.io.FileUtil;
import com.heima.springboot.common.Result;
import com.heima.springboot.exception.CustomException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
* 文件上传相关的接口
* */
@RestController
@RequestMapping("/files")
public class FileController {
    //System.getProperty("user.dir") 获取到你当前这个项目的根路径
    //完整的文件上传的路径
    private static final String filePath = System.getProperty("user.dir") + "/files/";

    @PostMapping("/upload")
    public Result upload(MultipartFile file) {//用文件流的形式接收前端的文件
        String originalFilename = file.getOriginalFilename();//xxx.png
        //判断是不是一个目录
        if (!FileUtil.isDirectory(filePath)) {//如果目录不存在则先创建目录
            FileUtil.mkdir(filePath);//创建一个目录
        }
        //提供文件存储的完整路径
        //给文件名加一个唯一标识
        String fileName = System.currentTimeMillis() + "_" + originalFilename;//通过现在的时间标注成唯一标识
        String realPath = filePath + fileName;//完整的文件路径
        //把文件写入某个磁盘路径下
        try {
            //输入流写入磁盘
            FileUtil.writeBytes(file.getBytes(), realPath);
        } catch (IOException e) {
            e.printStackTrace();
            throw new CustomException("500", "文件上传失败");
        }
        //返回一个网络连接
        //http://localhost:9090/files/download/xxxx.jpg
        String url = "http://localhost:9090/files/download/" + fileName;
        return Result.success(url);
    }

    /*
     * 文件下载
     * */
    @GetMapping("/download/{fileName}")
    public void download(@PathVariable String fileName, HttpServletResponse response) {
        try {
            response.addHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8));
            response.setContentType("application/octet-stream");
            OutputStream os = response.getOutputStream();
            String realPath = filePath + fileName;//完整的文件路径//http://localhost:9091/files/download/1743244012330_bg.jpg
            //获取文件的字数组
            byte[] bytes = FileUtil.readBytes(realPath);
            os.write(bytes);
            os.flush();
            os.close();
        } catch (IOException e) {
            e.printStackTrace();
            throw new CustomException("500", "文件下载失败");
        }
    }

    @PostMapping("/wang/upload")
    public Map<String, Object> wangEditorUpload(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();//xxx.png
        //判断是不是一个目录
        if (!FileUtil.isDirectory(filePath)) {//如果目录不存在则先创建目录
            FileUtil.mkdir(filePath);//创建一个目录
        }
        //提供文件存储的完整路径
        //给文件名加一个唯一标识
        String fileName = System.currentTimeMillis() + "_" + originalFilename;
        String realPath = filePath + fileName;//完整的文件路径
        //把文件写入某个磁盘路径下
        try {
            //输入流写入磁盘
            FileUtil.writeBytes(file.getBytes(), realPath);
        } catch (IOException e) {
            e.printStackTrace();
            throw new CustomException("500", "文件上传失败");
        }
        //返回一个网络连接
        //http://localhost:9090/files/download/xxxx.jpg
        String url = "http://localhost:9090/files/download/" + fileName;

        //wangEditor上传图片成功后,需要返回参数
        Map<String, Object> resmap = new HashMap<>();
        List<Map<String, Object>> list = new ArrayList<>();
        Map<String, Object> urlMap = new HashMap<>();
        urlMap.put("url", url);
        list.add(urlMap);
        resmap.put("errno", 0);
        resmap.put("data", list);
        return resmap;
    }

    // 多文件上传接口
    @PostMapping("/uploadMultiple")
    public Result uploadMultiple(@RequestParam("files") MultipartFile[] files) {
        try {
            List<String> urls = new ArrayList<>();

            for (MultipartFile file : files) {
                // 检查文件是否为空
                if (file.isEmpty()) continue;
                // 保存图片并返回URL
                String url = saveSingleFile(file);
                if (url != null) urls.add(url);
            }
            return Result.success(urls);

        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("500", "文件上传失败");
        }
    }

    private String saveSingleFile(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();

        // 创建目录
        if (!FileUtil.isDirectory(filePath)) {
            FileUtil.mkdir(filePath);
        }

        // 生成唯一文件名
        String fileName = System.currentTimeMillis() + "_" + originalFilename;
        String realPath = filePath + File.separator + fileName;

        // 保存文件
        FileUtil.writeBytes(file.getBytes(), realPath);

        // 返回访问URL
        return "http://localhost:9090/files/download/" + fileName;
    }
}
