package com.inspur.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.inspur.pojo.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper 接口
 * 继承 BaseMapper 即可获得 CRUD 方法
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}