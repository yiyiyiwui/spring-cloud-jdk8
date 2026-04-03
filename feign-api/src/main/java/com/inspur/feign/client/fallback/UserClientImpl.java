package com.inspur.feign.client.fallback;

import com.inspur.feign.client.UserClient;
import com.inspur.pojo.User;
import org.springframework.stereotype.Component;

/**
 * Feign 熔断降级实现类
 * 当 userservice 服务不可用或触发 Sentinel 熔断时，会执行这里的方法
 */
@Component
public class UserClientImpl implements UserClient {

    @Override
    public User findById(Long id) {
        User user = new User();
        user.setId(999L);
        user.setUsername("【Feign Sentinel 熔断降级默认值】服务暂时不可用");
        return user;
    }
}