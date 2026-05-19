package com.mixue.pos.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mixue.pos.entity.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}
