package com.inspur.feign.client;

import com.inspur.feign.client.fallback.UserClientImpl;
import com.inspur.pojo.User;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 用户 Feign 客户端接口
 * value = "userservice" 表示调用注册中心中名为 userservice 的服务
 * fallback 指定熔断降级类
 */
@FeignClient(value = "userservice", fallback = UserClientImpl.class)
public interface UserClient {

    /**
     * 根据 ID 查询用户（Feign 调用示例）
     * @param id 用户ID
     * @return User 对象
     */
    @GetMapping("/user/id/{id}")
    User findById(@PathVariable("id") Long id);
}