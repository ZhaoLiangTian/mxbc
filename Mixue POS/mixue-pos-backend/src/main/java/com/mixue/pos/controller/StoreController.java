package com.mixue.pos.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mixue.pos.dto.Result;
import com.mixue.pos.entity.Store;
import com.mixue.pos.service.StoreService;
import com.mixue.pos.util.CoordinateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 店铺管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/store")
public class StoreController {
    
    @Autowired
    private StoreService storeService;
    
    /**
     * 分页查询店铺列表
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> getStoreList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        
        LambdaQueryWrapper<Store> wrapper = new LambdaQueryWrapper<>();
        
        // 关键词搜索（店铺名称）
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Store::getName, keyword);
        }
        
        // 状态筛选
        if (status != null) {
            wrapper.eq(Store::getStatus, status);
        }
        
        // 按创建时间倒序
        wrapper.orderByDesc(Store::getCreateTime);
        
        Page<Store> storePage = new Page<>(page, pageSize);
        Page<Store> result = storeService.page(storePage, wrapper);
        
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());
        
        return Result.success(data);
    }
    
    /**
     * 查询店铺详情
     */
    @GetMapping("/{id}")
    public Result<Store> getStoreDetail(@PathVariable Long id) {
        Store store = storeService.getById(id);
        if (store == null) {
            return Result.error("店铺不存在");
        }
        return Result.success(store);
    }
    
    /**
     * 新增店铺
     */
    @PostMapping("/add")
    public Result<Boolean> createStore(@RequestBody Store store) {
        boolean success = storeService.save(store);
        if (success) {
            log.info("新增店铺成功: {}", store.getName());
            return Result.success(true);
        }
        return Result.error("新增店铺失败");
    }
    
    /**
     * 更新店铺
     */
    @PutMapping("/update/{id}")
    public Result<Boolean> updateStore(@PathVariable Long id, @RequestBody Store store) {
        store.setId(id);
        boolean success = storeService.updateById(store);
        if (success) {
            log.info("更新店铺成功: ID={}", id);
            return Result.success(true);
        }
        return Result.error("更新店铺失败");
    }
    
    /**
     * 删除店铺
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteStore(@PathVariable Long id) {
        boolean success = storeService.removeById(id);
        if (success) {
            log.info("删除店铺成功: ID={}", id);
            return Result.success(true);
        }
        return Result.error("删除店铺失败");
    }
    
    /**
     * 更新店铺状态（前端传入具体状态值）
     */
    @PutMapping("/status/{id}")
    public Result<Boolean> updateStoreStatus(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        Integer status = params.get("status");
        if (status == null) {
            return Result.error("状态参数不能为空");
        }
        
        Store store = new Store();
        store.setId(id);
        store.setStatus(status);
        
        boolean success = storeService.updateById(store);
        if (success) {
            log.info("更新店铺状态成功: ID={}, status={}", id, status);
            return Result.success(true);
        }
        return Result.error("更新状态失败");
    }
    
    /**
     * 附近店铺搜索（基于坐标）
     */
    @GetMapping("/nearby")
    public Result<List<Map<String, Object>>> getNearbyStores(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "5000") Double radius) {
        
        List<Store> allStores = storeService.list(
            new LambdaQueryWrapper<Store>()
                .eq(Store::getStatus, 1)
        );
        
        List<Map<String, Object>> nearbyStores = allStores.stream()
            .filter(store -> store.getLatitude() != null && store.getLongitude() != null)
            .map(store -> {
                double distance = CoordinateUtils.calculateDistance(
                    latitude, longitude,
                    store.getLatitude().doubleValue(),
                    store.getLongitude().doubleValue()
                );
                
                if (distance <= radius) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("store", store);
                    map.put("distance", Math.round(distance)); // 距离（米）
                    return map;
                }
                return null;
            })
            .filter(item -> item != null)
            .sorted((a, b) -> Double.compare(
                (Double) a.get("distance"),
                (Double) b.get("distance")
            ))
            .toList();
        
        return Result.success(nearbyStores);
    }
    
    /**
     * 店铺统计
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStoreStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // 总店铺数
        long totalCount = storeService.count();
        stats.put("totalCount", totalCount);
        
        // 启用店铺数
        long activeCount = storeService.count(
            new LambdaQueryWrapper<Store>().eq(Store::getStatus, 1)
        );
        stats.put("activeCount", activeCount);
        
        // 禁用店铺数
        long inactiveCount = totalCount - activeCount;
        stats.put("inactiveCount", inactiveCount);
        
        return Result.success(stats);
    }
}
