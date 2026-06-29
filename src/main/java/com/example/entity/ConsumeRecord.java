package com.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("consume_record") // 绑定数据库表
public class ConsumeRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long memberId; // 关联会员ID（对应member_info.id）

    private BigDecimal consumeAmount; // 消费金额

    private String consumeType; // 消费类型（游泳/饮品/课程）

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date consumeTime; // 消费时间（数据库自动生成）

    private String operator; // 操作员

    private BigDecimal originalAmount; // 消费原价

    private BigDecimal discountAmount; // 优惠金额

    private BigDecimal actualAmount; // 实付金额

}