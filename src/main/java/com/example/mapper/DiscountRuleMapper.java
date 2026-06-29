package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.DiscountRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface DiscountRuleMapper extends BaseMapper<DiscountRule> {
    // 根据会员等级查询折扣规则
    @Select("SELECT * FROM discount_rule WHERE member_level = #{level} AND deleted = 0 LIMIT 1")
    DiscountRule selectByMemberLevel(@Param("level") String level);
}