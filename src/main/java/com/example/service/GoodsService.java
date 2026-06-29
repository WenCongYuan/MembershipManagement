package com.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.entity.Goods;
import java.util.List;

public interface GoodsService extends IService<Goods> {
    /**
     * 查询所有商品（首页展示）
     */
    List<Goods> getAllGoods();

    /**
     * 购买商品
     * @param goodsId 商品ID
     * @param userPhone 当前登录用户手机号
     * @return 购买结果
     */
    boolean buyGoods(Long goodsId, String userPhone);
}