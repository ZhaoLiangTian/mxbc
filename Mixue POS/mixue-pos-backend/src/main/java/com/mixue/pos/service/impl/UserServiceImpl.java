package com.mixue.pos.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mixue.pos.entity.User;
import com.mixue.pos.mapper.UserMapper;
import com.mixue.pos.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
}
