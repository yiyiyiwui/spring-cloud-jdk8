package com.inspur.controller;

import com.inspur.common.Result;
import com.inspur.feign.client.UserClient;
import com.inspur.pojo.User;
import com.inspur.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户控制器
 * 演示：Nacos 动态配置刷新、Sentinel 熔断、Feign 调用、MyBatis-Plus CRUD
 */
@RestController
@RequestMapping("/user")
@RefreshScope   // 支持 Nacos 配置中心动态刷新
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserClient userClient;

    // 从 Nacos 或本地读取的配置（修改 Nacos 后刷新可见）
    @Value("${app.desc:默认本地配置值}")
    private String appDesc;

    /**
     * 获取动态配置示例
     */
    @GetMapping("/config")
    public Result<String> getConfig() {
        return Result.success("当前动态配置内容：" + appDesc);
    }

    /**
     * 根据 ID 查询用户（本地服务）
     */
    @GetMapping("/id/{id}")
    public Result<User> findById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            user = new User(id, "数据库中暂无该用户数据");
        }
        return Result.success(user);
    }

    /**
     * 通过 Feign 调用另一个实例（演示负载均衡 + Sentinel 熔断）
     */
    @GetMapping("/feign/id/{id}")
    public Result<User> feignFindById(@PathVariable Long id) {
        User user = userClient.findById(id);
        return Result.success(user);
    }

    /**
     * 新增用户
     */
    @PostMapping
    public Result<User> save(@RequestBody User user) {
        boolean saved = userService.save(user);
        return saved ? Result.success(user) : Result.error("新增失败");
    }

    /**
     * 查询所有用户
     */
    @GetMapping("/list")
    public Result<List<User>> list() {
        List<User> list = userService.list();
        return Result.success(list);
    }
}