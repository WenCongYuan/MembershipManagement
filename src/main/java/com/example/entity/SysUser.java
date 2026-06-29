package com.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 用户表实体类（对应sys_user表）
 */
@Data
@TableName("sys_user")
public class SysUser {
    @TableId(type = IdType.AUTO)
    private Long id; // 主键，对应member_info的user_id
    private String username; // 用户名
    private String phone; // 手机号（核心：会员手机号存在于此）
    private String password; // 密码（默认值：123456）
    private Integer role; // 0-超级管理员，1-商家管理员，2-普通用户
    private Integer status; // 0=禁用/冻结，1=启用/正常（新增）
    private Date createTime; // 创建时间
}