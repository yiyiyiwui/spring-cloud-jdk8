package com.inspur.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 用户实体类
 * 使用 MyBatis-Plus 注解映射数据库表
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("user")  // 对应数据库表名
public class User implements Serializable {

    @TableId(type = IdType.AUTO)  // 主键自增
    private Long id;

    private String username;
}