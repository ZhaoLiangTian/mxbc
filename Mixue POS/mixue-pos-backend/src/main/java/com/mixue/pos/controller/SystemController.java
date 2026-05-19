package com.mixue.pos.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mixue.pos.dto.Result;
import com.mixue.pos.entity.SysConfig;
import com.mixue.pos.entity.SysLog;
import com.mixue.pos.service.SysConfigService;
import com.mixue.pos.service.SysLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统管理控制器（配置和日志）
 */
@Slf4j
@RestController
@RequestMapping("/system")
public class SystemController {
    
    @Autowired
    private SysConfigService sysConfigService;
    
    @Autowired
    private SysLogService sysLogService;
    
    // ==================== 系统配置管理 ====================
    
    /**
     * 分页查询配置列表
     */
    @GetMapping("/config/list")
    public Result<Map<String, Object>> getConfigList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(SysConfig::getId);
        
        Page<SysConfig> configPage = new Page<>(page, pageSize);
        Page<SysConfig> result = sysConfigService.page(configPage, wrapper);
        
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());
        
        return Result.success(data);
    }
    
    /**
     * 查询配置
     */
    @GetMapping("/config/{key}")
    public Result<SysConfig> getConfig(@PathVariable String key) {
        SysConfig config = sysConfigService.getOne(
            new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigKey, key)
        );
        if (config == null) {
            return Result.error("配置不存在");
        }
        return Result.success(config);
    }
    
    /**
     * 新增配置
     */
    @PostMapping("/config/add")
    public Result<Boolean> createConfig(@RequestBody SysConfig config) {
        boolean success = sysConfigService.save(config);
        if (success) {
            log.info("新增配置成功: {}", config.getConfigKey());
            return Result.success(true);
        }
        return Result.error("新增配置失败");
    }
    
    /**
     * 更新配置
     */
    @PutMapping("/config/update")
    public Result<Boolean> updateConfig(@RequestBody SysConfig config) {
        boolean success = sysConfigService.updateById(config);
        if (success) {
            log.info("更新配置成功: {}", config.getConfigKey());
            return Result.success(true);
        }
        return Result.error("更新配置失败");
    }
    
    /**
     * 删除配置
     */
    @DeleteMapping("/config/{id}")
    public Result<Boolean> deleteConfig(@PathVariable Long id) {
        boolean success = sysConfigService.removeById(id);
        if (success) {
            log.info("删除配置成功: ID={}", id);
            return Result.success(true);
        }
        return Result.error("删除配置失败");
    }
    
    /**
     * 批量查询配置
     */
    @GetMapping("/config/batch")
    public Result<List<SysConfig>> getBatchConfigs(@RequestParam String keys) {
        String[] keyArray = keys.split(",");
        List<SysConfig> configs = sysConfigService.list(
            new LambdaQueryWrapper<SysConfig>()
                .in(SysConfig::getConfigKey, (Object[]) keyArray)
        );
        return Result.success(configs);
    }
    
    // ==================== 操作日志管理 ====================
    
    /**
     * 分页查询日志列表
     */
    @GetMapping("/log/list")
    public Result<Map<String, Object>> getLogList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        LambdaQueryWrapper<SysLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SysLog::getCreateTime);
        
        Page<SysLog> logPage = new Page<>(page, pageSize);
        Page<SysLog> result = sysLogService.page(logPage, wrapper);
        
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());
        
        return Result.success(data);
    }
}
