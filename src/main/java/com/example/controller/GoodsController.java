package com.example.controller;

import com.example.common.Result;
import com.example.entity.Goods;
import com.example.entity.SysUser;
import com.example.service.GoodsService;
import com.example.service.SysUserService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import javax.servlet.http.Cookie;

@RestController
@RequestMapping("/user/goods")
@CrossOrigin(origins = "http://127.0.0.1:5500", allowCredentials = "true")
public class GoodsController {

    @Resource
    private GoodsService goodsService;
    @Resource
    private SysUserService sysUserService;

    /**
     * 查询商品列表（无登录校验，直接返回）
     */
    @GetMapping("/list")
    public Result<List<Goods>> getGoodsList() {
        List<Goods> goodsList = goodsService.getAllGoods();
        return Result.success("查询成功", goodsList);
    }

    /**
     * 购买商品
     */
    @PostMapping("/buy/{goodsId}")
    public Result<?> buyGoods(@PathVariable Long goodsId, HttpServletRequest request) {
        SysUser currentUser = getCurrentUserByCookie(request);
        if (currentUser == null) {
            return Result.unauthorized("登录态失效，请重新登录");
        }

        try {
            // 传入用户手机号，调用业务方法
            goodsService.buyGoods(goodsId, currentUser.getPhone());
            return Result.success("购买成功");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    private SysUser getCurrentUserByCookie(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return null;
        }
        String phone = null;
        for (Cookie cookie : request.getCookies()) {
            if ("userToken".equals(cookie.getName())) {
                try {
                    String[] cookieValue = cookie.getValue().split("_");
                    if (cookieValue.length > 0) {
                        phone = cookieValue[0];
                    }
                } catch (Exception e) {
                    return null;
                }
                break;
            }
        }
        if (phone == null) {
            return null;
        }
        // 查询普通用户（role=2）
        return sysUserService.getOne(new QueryWrapper<SysUser>()
                .eq("phone", phone)
                .eq("role", 2));
    }
}