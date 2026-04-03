package com.inspur.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.inspur.mapper.UserMapper;
import com.inspur.pojo.User;
import com.inspur.service.UserService;
import org.springframework.stereotype.Service;

/**
 * 用户 Service 实现类
 * 继承 ServiceImpl 获得基础 CRUD 实现
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
}