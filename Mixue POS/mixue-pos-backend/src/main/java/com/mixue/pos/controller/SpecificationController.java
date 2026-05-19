package com.mixue.pos.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mixue.pos.dto.Result;
import com.mixue.pos.entity.Specification;
import com.mixue.pos.service.SpecificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 规格管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/specification")
public class SpecificationController {
    
    @Autowired
    private SpecificationService specificationService;
    
    /**
     * 分页查询规格列表
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> getSpecificationList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) String type) {
        
        LambdaQueryWrapper<Specification> wrapper = new LambdaQueryWrapper<>();
        
        if (productId != null) {
            wrapper.eq(Specification::getProductId, productId);
        }
        
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Specification::getType, type);
        }
        
        wrapper.orderByAsc(Specification::getType, Specification::getId);
        
        Page<Specification> specPage = new Page<>(page, pageSize);
        Page<Specification> result = specificationService.page(specPage, wrapper);
        
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());
        
        return Result.success(data);
    }
    
    /**
     * 查询规格详情
     */
    @GetMapping("/{id}")
    public Result<Specification> getSpecificationDetail(@PathVariable Long id) {
        Specification spec = specificationService.getById(id);
        if (spec == null) {
            return Result.error("规格不存在");
        }
        return Result.success(spec);
    }
    
    /**
     * 新增规格
     */
    @PostMapping("/add")
    public Result<Boolean> createSpecification(@RequestBody Specification spec) {
        boolean success = specificationService.save(spec);
        if (success) {
            log.info("新增规格成功: {}", spec.getName());
            return Result.success(true);
        }
        return Result.error("新增规格失败");
    }
    
    /**
     * 更新规格
     */
    @PutMapping("/update/{id}")
    public Result<Boolean> updateSpecification(@PathVariable Long id, @RequestBody Specification spec) {
        spec.setId(id);
        boolean success = specificationService.updateById(spec);
        if (success) {
            log.info("更新规格成功: ID={}", id);
            return Result.success(true);
        }
        return Result.error("更新规格失败");
    }
    
    /**
     * 删除规格
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteSpecification(@PathVariable Long id) {
        boolean success = specificationService.removeById(id);
        if (success) {
            log.info("删除规格成功: ID={}", id);
            return Result.success(true);
        }
        return Result.error("删除规格失败");
    }
    
    /**
     * 查询商品的所有规格
     */
    @GetMapping("/by-product")
    public Result<List<Specification>> getSpecificationsByProduct(@RequestParam Long productId) {
        List<Specification> specs = specificationService.list(
            new LambdaQueryWrapper<Specification>()
                .eq(Specification::getProductId, productId)
                .orderByAsc(Specification::getId)
        );
        return Result.success(specs);
    }
}
