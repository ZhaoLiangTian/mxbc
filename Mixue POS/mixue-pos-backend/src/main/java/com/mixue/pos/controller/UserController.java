package com.mixue.pos.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mixue.pos.dto.Result;
import com.mixue.pos.entity.User;
import com.mixue.pos.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 分页查询用户列表
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        // 关键词搜索（用户名或手机号）
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                             .or()
                             .like(User::getPhone, keyword));
        }
        
        wrapper.orderByDesc(User::getCreateTime);
        
        Page<User> userPage = new Page<>(page, pageSize);
        Page<User> result = userService.page(userPage, wrapper);
        
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());
        
        return Result.success(data);
    }
    
    /**
     * 查询用户详情
     */
    @GetMapping("/{id}")
    public Result<User> getUserDetail(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        // 不返回密码
        user.setPassword(null);
        return Result.success(user);
    }
    
    /**
     * 更新用户信息
     */
    @PutMapping("/update/{id}")
    public Result<Boolean> updateUser(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        // 不允许通过此接口修改密码
        user.setPassword(null);
        
        boolean success = userService.updateById(user);
        if (success) {
            log.info("更新用户信息成功: ID={}", id);
            return Result.success(true);
        }
        return Result.error("更新失败");
    }
    
    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    public Result<User> getUserInfo() {
        // TODO: 从JWT中获取用户ID
        // 这里简化处理，实际应该从SecurityContext或JWT中获取
        return Result.error("请先登录");
    }
    
    /**
     * 更新用户状态
     */
    @PutMapping("/status/{id}")
    public Result<Boolean> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        Integer status = params.get("status");
        if (status == null) {
            return Result.error("状态参数不能为空");
        }
        
        User user = new User();
        user.setId(id);
        user.setStatus(status);
        
        boolean success = userService.updateById(user);
        if (success) {
            log.info("更新用户状态成功: ID={}, status={}", id, status);
            return Result.success(true);
        }
        return Result.error("更新状态失败");
    }
}
