package com.mixue.pos.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mixue.pos.dto.Result;
import com.mixue.pos.entity.Product;
import com.mixue.pos.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 商品管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/product")
public class ProductController {
    
    @Autowired
    private ProductService productService;
    
    /**
     * 分页查询商品列表
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> getProductList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        
        // 店铺筛选
        if (storeId != null) {
            wrapper.eq(Product::getStoreId, storeId);
        }
        
        // 关键词搜索（商品名称）
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Product::getName, keyword);
        }
        
        // 状态筛选
        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        }
        
        // 按创建时间倒序
        wrapper.orderByDesc(Product::getCreateTime);
        
        Page<Product> productPage = new Page<>(page, pageSize);
        Page<Product> result = productService.page(productPage, wrapper);
        
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());
        
        return Result.success(data);
    }
    
    /**
     * 查询商品详情
     */
    @GetMapping("/{id}")
    public Result<Product> getProductDetail(@PathVariable Long id) {
        Product product = productService.getById(id);
        if (product == null) {
            return Result.error("商品不存在");
        }
        return Result.success(product);
    }
    
    /**
     * 新增商品
     */
    @PostMapping("/add")
    public Result<Boolean> createProduct(@RequestBody Product product) {
        boolean success = productService.save(product);
        if (success) {
            log.info("新增商品成功: {}", product.getName());
            return Result.success(true);
        }
        return Result.error("新增商品失败");
    }
    
    /**
     * 更新商品
     */
    @PutMapping("/update/{id}")
    public Result<Boolean> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        product.setId(id);
        boolean success = productService.updateById(product);
        if (success) {
            log.info("更新商品成功: ID={}", id);
            return Result.success(true);
        }
        return Result.error("更新商品失败");
    }
    
    /**
     * 删除商品
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteProduct(@PathVariable Long id) {
        boolean success = productService.removeById(id);
        if (success) {
            log.info("删除商品成功: ID={}", id);
            return Result.success(true);
        }
        return Result.error("删除商品失败");
    }
    
    /**
     * 更新商品状态
     */
    @PutMapping("/status/{id}")
    public Result<Boolean> updateProductStatus(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        Integer status = params.get("status");
        if (status == null) {
            return Result.error("状态参数不能为空");
        }
        
        Product product = new Product();
        product.setId(id);
        product.setStatus(status);
        
        boolean success = productService.updateById(product);
        if (success) {
            log.info("更新商品状态成功: ID={}, status={}", id, status);
            return Result.success(true);
        }
        return Result.error("更新状态失败");
    }
    
    /**
     * 商品统计
     */
    @GetMapping("/count")
    public Result<Map<String, Object>> getProductCount(@RequestParam(required = false) Long storeId) {
        Map<String, Object> stats = new HashMap<>();
        
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (storeId != null) {
            wrapper.eq(Product::getStoreId, storeId);
        }
        
        // 总商品数
        long totalCount = productService.count(wrapper);
        stats.put("totalCount", totalCount);
        
        // 启用商品数
        wrapper.eq(Product::getStatus, 1);
        long activeCount = productService.count(wrapper);
        stats.put("activeCount", activeCount);
        
        return Result.success(stats);
    }
}
