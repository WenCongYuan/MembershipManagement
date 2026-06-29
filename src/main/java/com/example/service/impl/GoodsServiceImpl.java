package com.example.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.entity.Goods;
import com.example.entity.MemberInfo;
import com.example.entity.SysUser;
import com.example.mapper.GoodsMapper;
import com.example.service.ConsumeRecordService;
import com.example.service.GoodsService;
import com.example.service.MemberInfoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@Service
public class GoodsServiceImpl extends ServiceImpl<GoodsMapper, Goods> implements GoodsService {

    @Resource
    private MemberInfoService memberInfoService;
    @Resource
    private ConsumeRecordService consumeRecordService;
    @Resource
    private com.example.mapper.SysUserMapper sysUserMapper;


    /**
     * 查询所有商品
     */
    @Override
    public List<Goods> getAllGoods() {
        return this.list();
    }

    /**
     * 购买商品
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean buyGoods(Long goodsId, String userPhone) {
        // 查询商品
        Goods goods = this.getById(goodsId);
        if (goods == null) {
            throw new RuntimeException("商品不存在");
        }

        // 通过手机号查询SysUser → 获取userId → 查询MemberInfo
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getPhone, userPhone);
        SysUser sysUser = sysUserMapper.selectOne(wrapper);
        if (sysUser == null) {
            throw new RuntimeException("用户不存在");
        }
        MemberInfo member = memberInfoService.getByUserId(sysUser.getId());
        if (member == null) {
            throw new RuntimeException("会员信息不存在");
        }

        // 余额校验
        BigDecimal price = goods.getPrice();
        if (member.getBalance().compareTo(price) < 0) {
            throw new RuntimeException("余额不足，请先充值");
        }

        // 扣减余额（调用你现有Mapper方法）
        boolean deductSuccess = memberInfoService.updateBalance(member.getId(), price);
        if (!deductSuccess) {
            throw new RuntimeException("扣款失败");
        }

        // 生成消费记录（适配你现有ConsumeRecord方法）
        consumeRecordService.consume(
                member.getId(),
                price,
                "商品购买",
                userPhone
        );

        return true;
    }
}