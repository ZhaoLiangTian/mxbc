package com.mixue.pos.util;

import com.wf.captcha.SpecCaptcha;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 验证码工具类
 */
@Slf4j
@Component
public class CaptchaUtil {
    
    // 使用内存存储验证码（生产环境建议使用 Redis）
    private static final Map<String, String> captchaStore = new ConcurrentHashMap<>();
    
    /**
     * 生成验证码
     */
    public Map<String, String> generateCaptcha(HttpServletResponse response) {
        SpecCaptcha captcha = new SpecCaptcha(130, 48, 4);
        String captchaKey = UUID.randomUUID().toString().replace("-", "");
        String captchaCode = captcha.text().toLowerCase();
        
        // 存储验证码（5分钟过期）
        captchaStore.put(captchaKey, captchaCode);
        
        // 设置响应头
        response.setContentType("image/png");
        response.setHeader("Pragma", "No-cache");
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expires", 0);
        
        try {
            captcha.out(response.getOutputStream());
        } catch (IOException e) {
            log.error("验证码输出失败", e);
            throw new RuntimeException("验证码生成失败");
        }
        
        Map<String, String> result = new HashMap<>();
        result.put("captchaKey", captchaKey);
        return result;
    }
    
    /**
     * 验证验证码
     */
    public boolean verifyCaptcha(String captchaKey, String userInput) {
        if (captchaKey == null || userInput == null) {
            return false;
        }
        
        String storedCode = captchaStore.get(captchaKey);
        if (storedCode == null) {
            return false;
        }
        
        // 验证后删除验证码
        captchaStore.remove(captchaKey);
        
        return storedCode.equalsIgnoreCase(userInput);
    }
}
