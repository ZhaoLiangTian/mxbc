package com.mixue.pos.controller;

import com.mixue.pos.dto.Result;
import com.mixue.pos.util.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 测试控制器 - 用于验证工具类功能
 */
@Slf4j
@RestController
@RequestMapping("/test")
public class TestController {
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private ImageService imageService;
    
    @Autowired
    private CaptchaUtil captchaUtil;
    
    @Autowired
    private AsyncUpdateUtils asyncUpdateUtils;
    
    /**
     * 测试密码加密
     */
    @GetMapping("/password")
    public Result<Map<String, String>> testPassword(@RequestParam String password) {
        String encoded = PasswordUtils.encode(password);
        boolean matches = PasswordUtils.matches(password, encoded);
        boolean isStrong = PasswordUtils.isStrongPassword(password);
        
        Map<String, String> result = new HashMap<>();
        result.put("encoded", encoded);
        result.put("matches", String.valueOf(matches));
        result.put("isStrong", String.valueOf(isStrong));
        
        return Result.success(result);
    }
    
    /**
     * 测试时间戳工具
     */
    @GetMapping("/timestamp")
    public Result<Map<String, Object>> testTimestamp() {
        LocalDateTime now = TimestampUtils.now();
        String formatted = TimestampUtils.format(now);
        LocalDateTime parsed = TimestampUtils.parse(formatted);
        
        Map<String, Object> result = new HashMap<>();
        result.put("now", now);
        result.put("formatted", formatted);
        result.put("parsed", parsed);
        
        return Result.success(result);
    }
    
    /**
     * 测试JWT Token
     */
    @GetMapping("/token")
    public Result<Map<String, Object>> testToken() {
        String token = jwtUtil.generateToken(1L, "admin", 1);
        Long userId = jwtUtil.getUserIdFromToken(token);
        boolean valid = jwtUtil.validateToken(token);
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", userId);
        result.put("valid", valid);
        
        return Result.success(result);
    }
    
    /**
     * 测试坐标计算
     */
    @GetMapping("/coordinate")
    public Result<Map<String, Object>> testCoordinate() {
        // 北京天安门
        double lat1 = 39.9042, lon1 = 116.4074;
        // 上海东方明珠
        double lat2 = 31.2304, lon2 = 121.4737;
        
        double distance = CoordinateUtils.calculateDistance(lat1, lon1, lat2, lon2);
        boolean inRadius = CoordinateUtils.isInRadius(lat1, lon1, lat2, lon2, 1000000);
        
        Map<String, Object> result = new HashMap<>();
        result.put("distance", distance);
        result.put("inRadius", inRadius);
        
        return Result.success(result);
    }
    
    /**
     * 测试异步任务
     */
    @GetMapping("/async")
    public Result<String> testAsync() {
        asyncUpdateUtils.asyncExecute(() -> {
            try {
                Thread.sleep(2000);
                log.info("异步任务执行完成");
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });
        
        return Result.success("异步任务已启动");
    }
    
    /**
     * 测试图片上传
     */
    @PostMapping("/upload")
    public Result<ImageService.ImageInfo> testUpload(@RequestParam("file") MultipartFile file) {
        ImageService.ImageInfo info = imageService.uploadToTemp(file);
        return Result.success(info);
    }
    
    /**
     * 测试 RSA 加密解密
     */
    @GetMapping("/rsa")
    public Result<Map<String, Object>> testRsa() {
        // 生成密钥对
        Map<String, String> keyPair = RsaUtil.generateKeyPair();
        String publicKey = keyPair.get("publicKey");
        String privateKey = keyPair.get("privateKey");
        
        // 前端使用公钥加密
        String originalPassword = "admin123";
        String encrypted = RsaUtil.encryptByPublicKey(originalPassword, publicKey);
        
        // 后端使用私钥解密
        String decrypted = RsaUtil.decryptByPrivateKey(encrypted, privateKey);
        
        Map<String, Object> result = new HashMap<>();
        result.put("original", originalPassword);
        result.put("encrypted", encrypted);
        result.put("decrypted", decrypted);
        result.put("matches", originalPassword.equals(decrypted));
        
        return Result.success(result);
    }
    
    /**
     * 测试店铺坐标功能
     */
    @GetMapping("/store-coordinate")
    public Result<Map<String, Object>> testStoreCoordinate() {
        // 模拟两个店铺坐标
        double store1Lat = 39.9042, store1Lon = 116.4074; // 北京
        double store2Lat = 31.2304, store2Lon = 121.4737; // 上海
        
        // 计算距离
        double distance = CoordinateUtils.calculateDistance(store1Lat, store1Lon, store2Lat, store2Lon);
        
        // 判断是否在 5km 范围内
        boolean inRange = CoordinateUtils.isInRadius(store1Lat, store1Lon, store2Lat, store2Lon, 5000);
        
        Map<String, Object> result = new HashMap<>();
        result.put("store1", Map.of("lat", store1Lat, "lon", store1Lon));
        result.put("store2", Map.of("lat", store2Lat, "lon", store2Lon));
        result.put("distanceKm", distance / 1000);
        result.put("in5kmRange", inRange);
        
        return Result.success(result);
    }
}
