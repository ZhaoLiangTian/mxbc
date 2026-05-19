package com.mixue.pos.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mixue.pos.entity.Store;
import com.mixue.pos.mapper.StoreMapper;
import com.mixue.pos.service.StoreService;
import org.springframework.stereotype.Service;

/**
 * 店铺服务实现类
 */
@Service
public class StoreServiceImpl extends ServiceImpl<StoreMapper, Store> implements StoreService {
}
