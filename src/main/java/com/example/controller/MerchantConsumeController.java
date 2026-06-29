package com.example.controller;

import com.example.common.Result;
import com.example.entity.ConsumeRecord;
import com.example.mapper.ConsumeRecordMapper;
import com.example.mapper.MemberInfoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 商家端-会员消费控制器
 */
@RestController
@RequestMapping("/merchant/consume")
@RequiredArgsConstructor
public class MerchantConsumeController {

    private final MemberInfoMapper memberInfoMapper;
    private final ConsumeRecordMapper consumeRecordMapper;

    /**
     * 会员消费接口（扣减余额+记录消费流水）
     */
    @PostMapping("/add")
    public Result consume(@RequestBody ConsumeDTO consumeDTO) {
        // 1. 基础参数校验
        if (consumeDTO.getMemberId() == null || consumeDTO.getAmount() == null || consumeDTO.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return new Result(400, "消费失败（会员ID/金额非法）", null);
        }
        try {
            // 2. 扣减会员余额 + 累加累计消费金额（数据库层面校验余额）
            int updateCount = memberInfoMapper.reduceBalanceAndAddTotalConsume(consumeDTO.getMemberId(), consumeDTO.getAmount());
            if (updateCount == 0) {
                return new Result(400, "消费失败（余额不足/会员不存在）", null);
            }

            // 3. 记录消费流水（适配consume_record表）
            ConsumeRecord record = new ConsumeRecord();
            record.setMemberId(consumeDTO.getMemberId());
            record.setConsumeAmount(consumeDTO.getAmount());
            record.setConsumeType(consumeDTO.getRemark()); // 备注暂作为消费类型
            record.setConsumeTime(new Date());
            record.setOperator("admin"); // 默认操作员，可后续扩展登录用户
            record.setOriginalAmount(consumeDTO.getAmount()); // 原价=实付（无优惠）
            record.setDiscountAmount(BigDecimal.ZERO); // 暂无优惠
            record.setActualAmount(consumeDTO.getAmount()); // 实付金额

            consumeRecordMapper.insert(record);
            return new Result(200, "消费成功", null);
        } catch (Exception e) {
            e.printStackTrace();
            return new Result(500, "消费失败（服务器异常）", null);
        }
    }

    /**
     * 查询指定会员的消费记录
     * 请求方式：GET
     * 参数：memberId（路径参数）
     */
    @GetMapping("/list/{memberId}")
    public Result getConsumeRecord(@PathVariable Long memberId) {
        try {
            // 调用Mapper查询会员消费记录
            List<ConsumeRecord> consumeList = consumeRecordMapper.selectByMemberId(memberId);
            return new Result(200, "查询消费记录成功", consumeList);
        } catch (Exception e) {
            e.printStackTrace();
            return new Result(500, "查询消费记录失败（服务器异常）", null);
        }
    }

    // 消费请求DTO
    public static class ConsumeDTO {
        private Long memberId;    // 会员ID
        private BigDecimal amount;// 消费金额
        private String remark;    // 备注/消费类型

        // Getter & Setter
        public Long getMemberId() { return memberId; }
        public void setMemberId(Long memberId) { this.memberId = memberId; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public String getRemark() { return remark; }
        public void setRemark(String remark) { this.remark = remark; }
    }
}