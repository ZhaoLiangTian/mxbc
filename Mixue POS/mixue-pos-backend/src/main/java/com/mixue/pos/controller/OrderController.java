package com.mixue.pos.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mixue.pos.dto.Result;
import com.mixue.pos.entity.Order;
import com.mixue.pos.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/list")
    public Result<Map<String, Object>> getOrderList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer orderType,
            @RequestParam(required = false) String keyword) {

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();

        if (storeId != null) {
            wrapper.eq(Order::getStoreId, storeId);
        }

        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }

        if (orderType != null) {
            wrapper.eq(Order::getOrderType, orderType);
        }

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Order::getOrderNo, keyword);
        }

        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> orderPage = new Page<>(page, pageSize);
        Page<Order> result = orderService.page(orderPage, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());

        return Result.success(data);
    }

    @GetMapping("/pickup/list")
    public Result<Map<String, Object>> getPickupOrderList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderType, 1);

        if (storeId != null) {
            wrapper.eq(Order::getStoreId, storeId);
        }

        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Order::getOrderNo, keyword)
                    .or().like(Order::getPickupCode, keyword);
        }

        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> orderPage = new Page<>(page, pageSize);
        Page<Order> result = orderService.page(orderPage, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());

        return Result.success(data);
    }

    @GetMapping("/delivery/list")
    public Result<Map<String, Object>> getDeliveryOrderList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderType, 2);

        if (storeId != null) {
            wrapper.eq(Order::getStoreId, storeId);
        }

        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Order::getOrderNo, keyword);
        }

        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> orderPage = new Page<>(page, pageSize);
        Page<Order> result = orderService.page(orderPage, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());

        return Result.success(data);
    }

    @GetMapping("/{id}")
    public Result<Order> getOrderDetail(@PathVariable Long id) {
        Order order = orderService.getById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        return Result.success(order);
    }

    @PostMapping("/create")
    public Result<Boolean> createOrder(@RequestBody Order order) {
        boolean success = orderService.save(order);
        if (success) {
            log.info("创建订单成功: {}", order.getOrderNo());
            return Result.success(true);
        }
        return Result.error("创建订单失败");
    }

    @PutMapping("/status/{id}")
    public Result<Boolean> updateOrderStatus(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        Integer status = params.get("status");
        if (status == null) {
            return Result.error("状态参数不能为空");
        }

        Order order = new Order();
        order.setId(id);
        order.setStatus(status);
        if (status == 3) {
            order.setCancelTime(LocalDateTime.now());
        }

        boolean success = orderService.updateById(order);
        if (success) {
            log.info("更新订单状态成功: ID={}, status={}", id, status);
            return Result.success(true);
        }
        return Result.error("更新状态失败");
    }

    @PutMapping("/cancel/{id}")
    public Result<Boolean> cancelOrder(@PathVariable Long id) {
        Order order = new Order();
        order.setId(id);
        order.setStatus(3);
        order.setCancelTime(LocalDateTime.now());

        boolean success = orderService.updateById(order);
        if (success) {
            log.info("取消订单成功: ID={}", id);
            return Result.success(true);
        }
        return Result.error("取消订单失败");
    }

    @PutMapping("/update/{id}")
    public Result<Boolean> updateOrder(@PathVariable Long id, @RequestBody Order order) {
        order.setId(id);
        boolean success = orderService.updateById(order);
        if (success) {
            log.info("更新订单成功: ID={}", id);
            return Result.success(true);
        }
        return Result.error("更新订单失败");
    }

    @GetMapping("/statistics/amount")
    public Result<Map<String, Object>> getOrderAmountStatistics(@RequestParam(required = false) Long storeId) {
        Map<String, Object> stats = new HashMap<>();

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (storeId != null) {
            wrapper.eq(Order::getStoreId, storeId);
        }

        var orders = orderService.list(wrapper);
        BigDecimal totalAmount = orders.stream()
            .map(Order::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        stats.put("totalAmount", totalAmount);
        stats.put("orderCount", orders.size());

        return Result.success(stats);
    }

    @GetMapping("/statistics/count")
    public Result<Map<String, Object>> getOrderCountStatistics(@RequestParam(required = false) Long storeId) {
        Map<String, Object> stats = new HashMap<>();

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (storeId != null) {
            wrapper.eq(Order::getStoreId, storeId);
        }

        long totalCount = orderService.count(wrapper);
        stats.put("totalCount", totalCount);

        for (int i = 0; i <= 3; i++) {
            wrapper.eq(Order::getStatus, i);
            long count = orderService.count(wrapper);
            stats.put("status" + i + "Count", count);
            wrapper = new LambdaQueryWrapper<>();
            if (storeId != null) {
                wrapper.eq(Order::getStoreId, storeId);
            }
        }

        return Result.success(stats);
    }
}