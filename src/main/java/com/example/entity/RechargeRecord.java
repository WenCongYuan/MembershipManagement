package com.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
@Data
@TableName("recharge_record")
public class RechargeRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long memberId; // 关联会员ID
    private BigDecimal rechargeAmount; // 充值金额
//    private String remark; // 备注
@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8") // 前端友好的时间格式
private Date rechargeTime;      // 充值时间（对应代码里的rechargeTime）
    private String operator;        // 操作员（对应代码里的operator）
}