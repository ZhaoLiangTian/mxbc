package com.mixue.pos.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mixue.pos.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
