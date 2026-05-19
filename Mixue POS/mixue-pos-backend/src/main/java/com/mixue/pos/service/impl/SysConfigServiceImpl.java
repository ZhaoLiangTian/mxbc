package com.mixue.pos.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mixue.pos.entity.SysConfig;
import com.mixue.pos.mapper.SysConfigMapper;
import com.mixue.pos.service.SysConfigService;
import org.springframework.stereotype.Service;

@Service
public class SysConfigServiceImpl extends ServiceImpl<SysConfigMapper, SysConfig> implements SysConfigService {
}
