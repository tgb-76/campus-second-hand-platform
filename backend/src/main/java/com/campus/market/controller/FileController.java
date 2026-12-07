package com.campus.market.controller;

import com.campus.market.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/** 图片上传：multipart 保存到 upload-dir，返回 /uploads/xx 访问地址 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) return Result.fail("文件为空");
        String orig = file.getOriginalFilename();
        String ext = orig != null && orig.contains(".")
                ? orig.substring(orig.lastIndexOf('.')) : ".png";
        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();
        String name = UUID.randomUUID().toString().replace("-", "") + ext;
        file.transferTo(new File(dir, name));
        return Result.ok("/uploads/" + name);
    }
}
