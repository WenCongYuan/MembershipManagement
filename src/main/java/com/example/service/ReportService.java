package com.example.service;

import com.example.dto.TradeDetailDTO;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

public interface ReportService {
    /**
     * 查询交易明细（支持时间范围/会员ID/交易类型筛选）
     */
    List<TradeDetailDTO> getTradeDetail(
            Date startTime,
            Date endTime,
            Long memberId,
            String tradeType // "充值"/"消费"/null（全部）
    );

    /**
     * 统计指定时间内的交易汇总
     */
    Map<String, Object> getTradeSummary(Date startTime, Date endTime);

    /**
     * 导出交易明细为Excel
     */
    void exportTradeDetail(
            HttpServletResponse response,
            Date startTime,
            Date endTime,
            Long memberId,
            String tradeType
    );
}