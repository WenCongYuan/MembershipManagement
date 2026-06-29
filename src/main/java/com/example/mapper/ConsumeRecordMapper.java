package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.ConsumeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface ConsumeRecordMapper extends BaseMapper<ConsumeRecord> {
    // 查询指定会员的消费记录
    @Select("SELECT * FROM consume_record WHERE member_id = #{memberId}")
    List<ConsumeRecord> selectByMemberId(@Param("memberId") Long memberId);
}