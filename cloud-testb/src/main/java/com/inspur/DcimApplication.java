package com.inspur;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * cloud-testa 服务启动类
 * 演示完整微服务功能：Nacos + Sentinel + Feign + MyBatis-Plus
 */
@SpringBootApplication
@EnableFeignClients   // 开启 Feign 客户端
@MapperScan("com.inspur.mapper")   // 扫描 Mapper
public class DcimApplication {

    public static void main(String[] args) {
        SpringApplication.run(DcimApplication.class, args);
    }
}