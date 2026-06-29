package com.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.example.constant.MemberLevelConstant;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 会员信息实体类（严格匹配member_info表字段）
 */
@Data
@TableName("member_info")
public class MemberInfo {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId; // 关联sys_user表的id
    private String name; // 会员姓名
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date birthday;
    private String memberLevel = MemberLevelConstant.LEVEL_NORMAL;
    private BigDecimal balance = BigDecimal.ZERO;
    private BigDecimal totalRecharge = BigDecimal.ZERO; // 累计充值（必须初始化为0）
    private BigDecimal totalConsume = BigDecimal.ZERO;
    private String currentLevel = MemberLevelConstant.LEVEL_NORMAL;
    @TableLogic
    private Integer deleted;
}