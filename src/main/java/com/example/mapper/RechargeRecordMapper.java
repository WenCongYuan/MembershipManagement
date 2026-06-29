package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.RechargeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RechargeRecordMapper extends BaseMapper<RechargeRecord> {
    // 查询指定会员的充值记录
    @Select("SELECT * FROM recharge_record WHERE member_id = #{memberId}")
    List<RechargeRecord> selectByMemberId(@Param("memberId") Long memberId);
}