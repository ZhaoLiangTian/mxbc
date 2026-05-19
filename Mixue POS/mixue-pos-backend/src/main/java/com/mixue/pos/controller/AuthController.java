package com.mixue.pos.controller;

import com.mixue.pos.dto.Result;
import com.mixue.pos.entity.Admin;
import com.mixue.pos.entity.Clerk;
import com.mixue.pos.mapper.AdminMapper;
import com.mixue.pos.mapper.ClerkMapper;
import com.mixue.pos.util.JwtUtil;
import com.mixue.pos.util.PasswordUtils;
import com.mixue.pos.util.RsaUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthController {
    
    @Autowired
    private AdminMapper adminMapper;
    
    @Autowired
    private ClerkMapper clerkMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    // 存储 RSA 私钥（生产环境应该存储在配置中心或数据库）
    private static String privateKey;
    private static String publicKey;
    
    static {
        Map<String, String> keyPair = RsaUtil.generateKeyPair();
        publicKey = keyPair.get("publicKey");
        privateKey = keyPair.get("privateKey");
    }
    
    /**
     * 获取 RSA 公钥（前端用于加密密码）
     */
    @GetMapping("/public-key")
    public Result<Map<String, String>> getPublicKey() {
        Map<String, String> result = new HashMap<>();
        result.put("publicKey", publicKey);
        return Result.success(result);
    }
    
    /**
     * 管理员登录
     */
    @PostMapping("/admin/login")
    public Result<Map<String, Object>> adminLogin(@RequestBody LoginRequest request) {
        // 解密前端传来的密码
        String decryptedPassword = RsaUtil.decryptByPrivateKey(request.getPassword(), privateKey);
        
        // 查询管理员
        Admin admin = adminMapper.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Admin>()
                .eq(Admin::getUsername, request.getUsername())
        );
        
        if (admin == null) {
            return Result.error("用户名或密码错误");
        }
        
        // 验证密码
        if (!PasswordUtils.matches(decryptedPassword, admin.getPassword())) {
            return Result.error("用户名或密码错误");
        }
        
        // 检查状态
        if (admin.getStatus() == 0) {
            return Result.error("账号已被禁用");
        }
        
        // 生成 Token
        String token = jwtUtil.generateToken(admin.getId(), "admin", admin.getRoleId());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", admin.getId());
        result.put("username", admin.getUsername());
        result.put("roleId", admin.getRoleId());
        
        log.info("管理员登录成功: {}", admin.getUsername());
        return Result.success(result);
    }
    
    /**
     * 店员登录
     */
    @PostMapping("/clerk/login")
    public Result<Map<String, Object>> clerkLogin(@RequestBody LoginRequest request) {
        // 解密前端传来的密码
        String decryptedPassword = RsaUtil.decryptByPrivateKey(request.getPassword(), privateKey);
        
        // 查询店员
        Clerk clerk = clerkMapper.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Clerk>()
                .eq(Clerk::getUsername, request.getUsername())
        );
        
        if (clerk == null) {
            return Result.error("用户名或密码错误");
        }
        
        // 验证密码
        if (!PasswordUtils.matches(decryptedPassword, clerk.getPassword())) {
            return Result.error("用户名或密码错误");
        }
        
        // 检查状态
        if (clerk.getStatus() == 0) {
            return Result.error("账号已被禁用");
        }
        
        // 生成 Token
        String token = jwtUtil.generateToken(clerk.getId(), "clerk", 2);
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", clerk.getId());
        result.put("username", clerk.getUsername());
        result.put("storeId", clerk.getStoreId());
        
        log.info("店员登录成功: {}", clerk.getUsername());
        return Result.success(result);
    }
    
    /**
     * 管理员注册（仅用于测试）
     */
    @PostMapping("/admin/register")
    public Result<Boolean> adminRegister(@RequestBody RegisterRequest request) {
        // 检查用户名是否已存在
        Long count = adminMapper.selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Admin>()
                .eq(Admin::getUsername, request.getUsername())
        );
        
        if (count > 0) {
            return Result.error("用户名已存在");
        }
        
        // 解密密码并加密存储
        String decryptedPassword = RsaUtil.decryptByPrivateKey(request.getPassword(), privateKey);
        String encodedPassword = PasswordUtils.encode(decryptedPassword);
        
        Admin admin = new Admin();
        admin.setUsername(request.getUsername());
        admin.setPassword(encodedPassword);
        admin.setRoleId(2); // 普通管理员
        admin.setStatus(1);
        
        adminMapper.insert(admin);
        
        log.info("管理员注册成功: {}", request.getUsername());
        return Result.success(true);
    }
    
    /**
     * 店员注册（需要指定店铺ID）
     */
    @PostMapping("/clerk/register")
    public Result<Boolean> clerkRegister(@RequestBody ClerkRegisterRequest request) {
        // 检查用户名是否已存在
        Long count = clerkMapper.selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Clerk>()
                .eq(Clerk::getUsername, request.getUsername())
        );
        
        if (count > 0) {
            return Result.error("用户名已存在");
        }
        
        // 解密密码并加密存储
        String decryptedPassword = RsaUtil.decryptByPrivateKey(request.getPassword(), privateKey);
        String encodedPassword = PasswordUtils.encode(decryptedPassword);
        
        Clerk clerk = new Clerk();
        clerk.setUsername(request.getUsername());
        clerk.setPassword(encodedPassword);
        clerk.setNickname(request.getNickname());
        clerk.setPhone(request.getPhone());
        clerk.setStoreId(request.getStoreId());
        clerk.setStatus(1);
        
        clerkMapper.insert(clerk);
        
        log.info("店员注册成功: {}, 店铺ID: {}", request.getUsername(), request.getStoreId());
        return Result.success(true);
    }
    
    @Data
    public static class LoginRequest {
        private String username;
        private String password; // RSA 加密后的密码
    }
    
    @Data
    public static class RegisterRequest {
        private String username;
        private String password; // RSA 加密后的密码
    }
    
    @Data
    public static class ClerkRegisterRequest {
        private String username;
        private String password; // RSA 加密后的密码
        private String nickname;
        private String phone;
        private Long storeId;
    }
}
