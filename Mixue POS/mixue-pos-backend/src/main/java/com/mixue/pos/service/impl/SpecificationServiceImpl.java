package com.mixue.pos.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mixue.pos.entity.Specification;
import com.mixue.pos.mapper.SpecificationMapper;
import com.mixue.pos.service.SpecificationService;
import org.springframework.stereotype.Service;

/**
 * 规格服务实现类
 */
@Service
public class SpecificationServiceImpl extends ServiceImpl<SpecificationMapper, Specification> implements SpecificationService {
}
