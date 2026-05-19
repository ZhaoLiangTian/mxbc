package com.mixue.pos.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mixue.pos.entity.Order;
import com.mixue.pos.mapper.OrderMapper;
import com.mixue.pos.service.OrderService;
import org.springframework.stereotype.Service;

/**
 * 订单服务实现类
 */
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {
}
