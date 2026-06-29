package com.example.controller;

import com.example.common.Result;
import com.example.entity.Goods;
import com.example.service.GoodsService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.List;

/**
 * 商家端：商品管理控制器（增删改查）
 */
@RestController
@RequestMapping("/merchant/goods")
@CrossOrigin(origins = "http://127.0.0.1:5500", allowCredentials = "true")
public class MerchantGoodsController {

    @Resource
    private GoodsService goodsService;

    /**
     * 查询所有商品列表
     */
    @GetMapping("/list")
    public Result<List<Goods>> getGoodsList(HttpSession session) {
        // 登录校验
        if (session.getAttribute("loginAdmin") == null) {
            return Result.unauthorized("请先登录");
        }
        List<Goods> list = goodsService.list();
        return Result.success("查询成功", list);
    }

    /**
     * 新增商品
     */
    @PostMapping("/add")
    public Result<?> addGoods(
            @RequestParam String goodsName,
            @RequestParam BigDecimal price,
            HttpSession session) {
        if (session.getAttribute("loginAdmin") == null) {
            return Result.unauthorized("请先登录");
        }
        // 参数校验
        if (goodsName == null || goodsName.trim().isEmpty() || price.compareTo(BigDecimal.ZERO) <= 0) {
            return Result.badRequest("商品名称不能为空，价格必须大于0");
        }
        Goods goods = new Goods();
        goods.setGoodsName(goodsName);
        goods.setPrice(price);
        boolean save = goodsService.save(goods);
        return save ? Result.success("新增成功") : Result.error("新增失败");
    }

    /**
     * 修改商品
     */
    @PostMapping("/update")
    public Result<?> updateGoods(
            @RequestParam Long id,
            @RequestParam String goodsName,
            @RequestParam BigDecimal price,
            HttpSession session) {
        if (session.getAttribute("loginAdmin") == null) {
            return Result.unauthorized("请先登录");
        }
        if (id == null || goodsName == null || goodsName.trim().isEmpty() || price.compareTo(BigDecimal.ZERO) <= 0) {
            return Result.badRequest("参数不合法");
        }
        Goods goods = new Goods();
        goods.setId(id);
        goods.setGoodsName(goodsName);
        goods.setPrice(price);
        boolean update = goodsService.updateById(goods);
        return update ? Result.success("修改成功") : Result.error("修改失败");
    }

    /**
     * 删除商品
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> deleteGoods(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("loginAdmin") == null) {
            return Result.unauthorized("请先登录");
        }
        boolean remove = goodsService.removeById(id);
        return remove ? Result.success("删除成功") : Result.error("删除失败");
    }
}