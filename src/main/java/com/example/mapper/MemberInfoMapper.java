package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.MemberInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;

@Mapper
public interface MemberInfoMapper extends BaseMapper<MemberInfo> {

    /**
     * 充值用：累加余额 + 累加累计充值金额
     */
    @Update("UPDATE member_info " +
            "SET balance = balance + #{amount}, total_recharge = total_recharge + #{amount} " +
            "WHERE id = #{memberId}")
    int addBalanceAndTotalRecharge(@Param("memberId") Long memberId, @Param("amount") BigDecimal amount);

    /**
     * 消费用：扣减余额 + 累加累计消费金额
     */
    // 消费：扣减余额+累加累计消费（余额不足时更新失败，返回0）
    @Update("UPDATE member_info SET balance = balance - #{amount}, total_consume = total_consume + #{amount} WHERE id = #{memberId} AND balance >= #{amount}")
    int reduceBalanceAndAddTotalConsume(@Param("memberId") Long memberId, @Param("amount") BigDecimal amount);



    // 更新会员等级（member_level + current_level）
    @Update("UPDATE member_info SET member_level = #{level}, current_level = #{level} WHERE id = #{memberId}")
    int updateMemberLevel(@Param("memberId") Long memberId, @Param("level") String level);

    // 根据用户ID查询会员信息
    @Select("SELECT * FROM member_info WHERE user_id = #{userId} AND deleted = 0 LIMIT 1")
    MemberInfo selectByUserId(@Param("userId") Long userId);
}

