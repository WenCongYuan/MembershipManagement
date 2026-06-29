package com.example.service.impl;

import com.alibaba.excel.EasyExcel;
import com.example.dto.TradeDetailDTO;
import com.example.entity.ConsumeRecord;
import com.example.entity.MemberInfo;
import com.example.entity.RechargeRecord;
import com.example.mapper.ConsumeRecordMapper;
import com.example.mapper.MemberInfoMapper;
import com.example.mapper.RechargeRecordMapper;
import com.example.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.*;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private RechargeRecordMapper rechargeRecordMapper;
    @Autowired
    private ConsumeRecordMapper consumeRecordMapper;
    @Autowired
    private MemberInfoMapper memberInfoMapper;

    /**
     * 查询交易明细（合并充值+消费记录）
     */
    @Override
    public List<TradeDetailDTO> getTradeDetail(Date startTime, Date endTime, Long memberId, String tradeType) {
        List<TradeDetailDTO> result = new ArrayList<>();

        // 1. 查询充值记录（如果筛选条件包含充值）
        if (tradeType == null || "充值".equals(tradeType)) {
            List<RechargeRecord> rechargeList = queryRechargeRecord(startTime, endTime, memberId);
            if (!CollectionUtils.isEmpty(rechargeList)) {
                for (RechargeRecord record : rechargeList) {
                    TradeDetailDTO dto = new TradeDetailDTO();
                    dto.setId(record.getId());
                    dto.setMemberId(record.getMemberId());
                    dto.setMemberName(getMemberName(record.getMemberId()));
                    dto.setTradeType("充值");
                    dto.setAmount(record.getRechargeAmount());
                    dto.setTradeTime(record.getRechargeTime());
                    dto.setOperator(record.getOperator());
                    dto.setMemberLevel(getMemberLevel(record.getMemberId()));
                    result.add(dto);
                }
            }
        }

        // 2. 查询消费记录（如果筛选条件包含消费）
        if (tradeType == null || "消费".equals(tradeType)) {
            List<ConsumeRecord> consumeList = queryConsumeRecord(startTime, endTime, memberId);
            if (!CollectionUtils.isEmpty(consumeList)) {
                for (ConsumeRecord record : consumeList) {
                    TradeDetailDTO dto = new TradeDetailDTO();
                    dto.setId(record.getId());
                    dto.setMemberId(record.getMemberId());
                    dto.setMemberName(getMemberName(record.getMemberId()));
                    dto.setTradeType("消费");
                    dto.setAmount(record.getConsumeAmount());
                    dto.setTypeDesc(record.getConsumeType());
                    dto.setTradeTime(record.getConsumeTime());
                    dto.setOperator(record.getOperator());
                    dto.setMemberLevel(getMemberLevel(record.getMemberId()));
                    result.add(dto);
                }
            }
        }

        // 3. 按交易时间排序（最新的在前）
        result.sort((o1, o2) -> o2.getTradeTime().compareTo(o1.getTradeTime()));
        return result;
    }

    /**
     * 统计交易汇总
     */
    @Override
    public Map<String, Object> getTradeSummary(Date startTime, Date endTime) {
        Map<String, Object> summary = new HashMap<>();

        // 1. 统计总充值
        List<RechargeRecord> rechargeList = queryRechargeRecord(startTime, endTime, null);
        BigDecimal totalRecharge = BigDecimal.ZERO;
        for (RechargeRecord record : rechargeList) {
            totalRecharge = totalRecharge.add(record.getRechargeAmount());
        }

        // 2. 统计总消费
        List<ConsumeRecord> consumeList = queryConsumeRecord(startTime, endTime, null);
        BigDecimal totalConsume = BigDecimal.ZERO;
        for (ConsumeRecord record : consumeList) {
            totalConsume = totalConsume.add(record.getConsumeAmount());
        }

        // 3. 计算余额总变动（充值-消费）
        BigDecimal balanceChange = totalRecharge.subtract(totalConsume);

        summary.put("totalRecharge", totalRecharge);
        summary.put("totalConsume", totalConsume);
        summary.put("balanceChange", balanceChange);
        summary.put("rechargeCount", rechargeList.size());
        summary.put("consumeCount", consumeList.size());
        return summary;
    }

    /**
     * 导出交易明细为Excel
     */
    @Override
    public void exportTradeDetail(HttpServletResponse response, Date startTime, Date endTime, Long memberId, String tradeType) {
        try {
            // 1. 设置响应头（指定Excel格式，避免乱码）
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("会员交易明细_" + new Date().getTime(), "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

            // 2. 查询数据并导出
            List<TradeDetailDTO> data = getTradeDetail(startTime, endTime, memberId, tradeType);
            EasyExcel.write(response.getOutputStream(), TradeDetailDTO.class)
                    .sheet("交易明细")
                    .doWrite(data);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ========== 私有辅助方法 ==========
    /**
     * 按条件查询充值记录
     */
    private List<RechargeRecord> queryRechargeRecord(Date startTime, Date endTime, Long memberId) {
        // 新手简化版：先查询全部，再内存筛选（进阶版可写动态SQL）
        List<RechargeRecord> all = rechargeRecordMapper.selectList(null);
        List<RechargeRecord> filter = new ArrayList<>();
        for (RechargeRecord record : all) {
            boolean match = true;
            // 时间筛选
            if (startTime != null && record.getRechargeTime().before(startTime)) match = false;
            if (endTime != null && record.getRechargeTime().after(endTime)) match = false;
            // 会员ID筛选
            if (memberId != null && !memberId.equals(record.getMemberId())) match = false;
            if (match) filter.add(record);
        }
        return filter;
    }

    /**
     * 按条件查询消费记录
     */
    private List<ConsumeRecord> queryConsumeRecord(Date startTime, Date endTime, Long memberId) {
        List<ConsumeRecord> all = consumeRecordMapper.selectList(null);
        List<ConsumeRecord> filter = new ArrayList<>();
        for (ConsumeRecord record : all) {
            boolean match = true;
            if (startTime != null && record.getConsumeTime().before(startTime)) match = false;
            if (endTime != null && record.getConsumeTime().after(endTime)) match = false;
            if (memberId != null && !memberId.equals(record.getMemberId())) match = false;
            if (match) filter.add(record);
        }
        return filter;
    }

    /**
     * 获取会员姓名
     */
    private String getMemberName(Long memberId) {
        MemberInfo member = memberInfoMapper.selectById(memberId);
        return member == null ? "未知" : member.getName();
    }

    /**
     * 获取会员等级
     */
    private String getMemberLevel(Long memberId) {
        MemberInfo member = memberInfoMapper.selectById(memberId);
        return member == null ? "普通" : member.getCurrentLevel();
    }
}