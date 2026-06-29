package com.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 商品表
 */
@Data
@TableName("goods")
public class Goods {
    // 商品ID（主键自增）
    @TableId(type = IdType.AUTO)
    private Long id;
    // 商品名称
    private String goodsName;
    // 商品价格
    private BigDecimal price;
}