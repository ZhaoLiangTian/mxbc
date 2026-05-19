package com.mixue.pos.util;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 图片处理工具类
 */
@Slf4j
@Component
public class ImageService {
    
    @Value("${upload.path:./uploads}")
    private String uploadPath;
    
    /**
     * 获取绝对的上传路径
     */
    private String getAbsoluteUploadPath() {
        String userDir = System.getProperty("user.dir");
        if (uploadPath.startsWith(".")) {
            return Paths.get(userDir, uploadPath.substring(1)).toString();
        }
        return uploadPath;
    }
    
    /**
     * 上传至临时目录
     */
    public ImageInfo uploadToTemp(MultipartFile file) {
        try {
            String originalFilename = file.getOriginalFilename();
            String suffix = originalFilename != null && originalFilename.contains(".") 
                    ? originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
            
            // 验证扩展名
            String lowerSuffix = suffix.toLowerCase();
            if (!lowerSuffix.equals(".jpg") && !lowerSuffix.equals(".jpeg") && 
                !lowerSuffix.equals(".png") && !lowerSuffix.equals(".gif") &&
                !lowerSuffix.equals(".webp")) {
                throw new RuntimeException("不支持的图片格式");
            }
            
            String dateFolder = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            String fileName = UUID.randomUUID().toString().replace("-", "") + suffix;
            String relativeKey = "temp/" + dateFolder + "/" + fileName;
            
            Path targetPath = Paths.get(getAbsoluteUploadPath(), relativeKey);
            Files.createDirectories(targetPath.getParent());
            file.transferTo(targetPath.toFile());
            
            log.info("图片已上传至临时目录: {}", relativeKey);
            return new ImageInfo(relativeKey, "/uploads/" + relativeKey);
        } catch (Exception e) {
            log.error("临时图片上传失败", e);
            throw new RuntimeException("图片上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 迁移至正式目录
     */
    public ImageInfo migrateToFormal(String tempFileKey, String tableName, Long recordId, String fieldName) {
        try {
            String suffix = tempFileKey.substring(tempFileKey.lastIndexOf("."));
            String idPart = (recordId != null) ? String.valueOf(recordId) : "temp";
            String formalRelativeDir = tableName + "/" + idPart + "/";
            String fileName = fieldName + "_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8) + suffix;
            String formalFileKey = formalRelativeDir + fileName;
            
            Path sourcePath = Paths.get(getAbsoluteUploadPath(), tempFileKey);
            Path targetPath = Paths.get(getAbsoluteUploadPath(), formalFileKey);
            
            Files.createDirectories(targetPath.getParent());
            Files.move(sourcePath, targetPath);
            
            log.info("图片已从临时目录迁移至正式目录: {} -> {}", tempFileKey, formalFileKey);
            return new ImageInfo(formalFileKey, "/uploads/" + formalFileKey);
        } catch (Exception e) {
            log.error("图片迁移失败", e);
            throw new RuntimeException("图片保存失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除图片
     */
    public void deleteImage(String fileKey) {
        if (fileKey == null || fileKey.isEmpty()) return;
        try {
            Path filePath = Paths.get(getAbsoluteUploadPath(), fileKey);
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                log.info("图片已删除: {}", fileKey);
            }
        } catch (Exception e) {
            log.error("图片删除失败: {}", fileKey, e);
        }
    }
    
    @Data
    public static class ImageInfo {
        private String fileKey;
        private String url;
        
        public ImageInfo(String fileKey, String url) {
            this.fileKey = fileKey;
            this.url = url;
        }
    }
}

