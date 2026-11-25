package com.familyschool.controller;

import com.familyschool.common.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传Controller
 */
@Api(tags = "文件管理")
@RestController
@RequestMapping("/files")
public class FileController {
    
    @Value("${file.upload.path}")
    private String uploadPath;
    
    @ApiOperation("上传文件")
    @PostMapping("/upload")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择文件");
        }
        
        try {
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.isEmpty()) {
                return Result.error("文件名不能为空");
            }
            int dotIndex = originalFilename.lastIndexOf(".");
            String suffix = dotIndex >= 0 ? originalFilename.substring(dotIndex) : "";
            String newFilename = UUID.randomUUID().toString().replace("-", "") + suffix;
            
            // 按日期创建目录
            String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String dirPath = uploadPath + dateDir;
            File dir = new File(dirPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            // 保存文件
            String filePath = dirPath + "/" + newFilename;
            file.transferTo(new File(filePath));
            
            // 返回文件信息
            Map<String, String> result = new HashMap<>();
            result.put("originalName", originalFilename);
            result.put("fileName", newFilename);
            result.put("filePath", dateDir + "/" + newFilename);
            result.put("url", "/api/files/" + dateDir + "/" + newFilename);
            
            return Result.success(result);
        } catch (IOException e) {
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }
    
    @ApiOperation("获取文件")
    @GetMapping("/{year}/{month}/{day}/{filename}")
    public void getFile(@PathVariable String year,
                        @PathVariable String month,
                        @PathVariable String day,
                        @PathVariable String filename,
                        HttpServletResponse response) {
        String filePath = uploadPath + year + "/" + month + "/" + day + "/" + filename;
        File file = new File(filePath);
        
        if (!file.exists()) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        
        try (FileInputStream fis = new FileInputStream(file);
             OutputStream os = response.getOutputStream()) {
            
            int dotIdx = filename.lastIndexOf(".");
            String suffix = dotIdx >= 0 ? filename.substring(dotIdx + 1).toLowerCase() : "";
            String contentType = getContentType(suffix);
            response.setContentType(contentType);
            
            // 输出文件
            byte[] buffer = new byte[1024];
            int len;
            while ((len = fis.read(buffer)) != -1) {
                os.write(buffer, 0, len);
            }
            os.flush();
        } catch (IOException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 根据文件后缀获取Content-Type
     */
    private String getContentType(String suffix) {
        switch (suffix) {
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            case "pdf":
                return "application/pdf";
            case "doc":
                return "application/msword";
            case "docx":
                return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case "xls":
                return "application/vnd.ms-excel";
            case "xlsx":
                return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            default:
                return "application/octet-stream";
        }
    }
}









