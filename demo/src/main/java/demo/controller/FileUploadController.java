package demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@RestController
public class FileUploadController {
    
    @Autowired
    private ObjectMapper objectMapper;
    
    // 文件上传目录
    private static final String UPLOAD_DIR = "uploads/";
    
    // 通用文件上传端点
    @PostMapping("/api/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) {
        return uploadImage(file);
    }
    
    // 图片上传端点
    @PostMapping("/api/upload/image")
    public ResponseEntity<?> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            // 检查文件是否为空
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("{\"success\":false,\"message\":\"请选择文件\",\"data\":null}");
            }
            
            // 检查文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return ResponseEntity.badRequest().body("{\"success\":false,\"message\":\"只支持图片文件\",\"data\":null}");
            }
            
            // 创建上传目录（使用绝对路径）
            String currentDir = System.getProperty("user.dir");
            // 确保文件保存到demo/uploads目录，与静态资源配置一致
            String uploadPath = currentDir + File.separator + "demo" + File.separator + UPLOAD_DIR;
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }
            
            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString() + fileExtension;
            
            // 保存文件
            Path filePath = Paths.get(uploadPath + filename);
            Files.copy(file.getInputStream(), filePath);
            
            // 返回文件URL（不包含完整域名，让前端自己拼接）
            String fileUrl = "/uploads/" + filename;
            
            System.out.println("文件上传成功: " + filePath.toString());
            System.out.println("文件URL: " + fileUrl);
            
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", true);
            response.put("message", "文件上传成功");
            response.put("data", fileUrl);
            
            return ResponseEntity.ok(response.toString());
            
        } catch (IOException e) {
            System.err.println("文件上传失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("{\"success\":false,\"message\":\"文件上传失败: " + e.getMessage() + "\",\"data\":null}");
        }
    }
} 