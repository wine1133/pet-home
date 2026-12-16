package com.pethome.controller;

import com.pethome.common.ApiResponse;
import com.pethome.common.BizException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class UploadController {
    private static final Set<String> ALLOWED_EXTENSIONS = new HashSet<>(Arrays.asList("jpg", "jpeg", "png", "webp", "gif"));
    private static final long MAX_SIZE = 5L * 1024 * 1024;

    @Value("${app.upload-dir:./uploads}")
    private String uploadDir;

    @PostMapping("/image")
    public ApiResponse<Map<String, String>> image(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) throw new BizException("请选择要上传的图片");
        if (file.getSize() > MAX_SIZE) throw new BizException("图片不能超过 5MB");
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        int dot = original.lastIndexOf('.');
        String extension = dot >= 0 ? original.substring(dot + 1).toLowerCase() : "";
        if (!ALLOWED_EXTENSIONS.contains(extension)) throw new BizException("仅支持 JPG、PNG、WEBP、GIF 图片");
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase();
        if (!contentType.startsWith("image/")) throw new BizException("上传文件不是图片");
        try {
            Path directory = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(directory);
            String filename = UUID.randomUUID().toString().replace("-", "") + "." + ("jpeg".equals(extension) ? "jpg" : extension);
            file.transferTo(directory.resolve(filename).toFile());
            Map<String, String> data = new HashMap<>();
            data.put("url", "/uploads/" + filename);
            return ApiResponse.ok("上传成功", data);
        } catch (IOException e) {
            throw new BizException("图片保存失败，请稍后重试");
        }
    }
}
