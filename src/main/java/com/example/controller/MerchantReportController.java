package com.example.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.common.Result;
import com.example.dto.MemberPageQueryDTO;
import com.example.dto.TradeDetailDTO;
import com.example.entity.MemberInfo;
import com.example.service.MemberInfoService;
import com.example.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 商家端-会员交易报表控制器
 */
@RestController
@RequestMapping("/merchant/report")
@RequiredArgsConstructor
public class MerchantReportController {

    private final ReportService reportService;
    private final MemberInfoService memberInfoService;

    /**
     * 查询交易明细
     * @param startTime 开始时间（格式：yyyy-MM-dd HH:mm:ss）
     * @param endTime 结束时间
     * @param memberId 会员ID（可选）
     * @param tradeType 交易类型（充值/消费/全部，可选）
     */
    @GetMapping("/detail")
    public Result getTradeDetail(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endTime,
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) String tradeType
    ) {
        List<TradeDetailDTO> detailList = reportService.getTradeDetail(startTime, endTime, memberId, tradeType);
        return new Result(200, "查询交易明细成功", detailList);
    }

    /**
     * 统计交易汇总
     */
    @GetMapping("/summary")
    public Result getTradeSummary(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endTime
    ) {
        Map<String, Object> summary = reportService.getTradeSummary(startTime, endTime);
        return new Result(200, "查询交易汇总成功", summary);
    }

    /**
     * 导出交易明细为Excel
     */
    @GetMapping("/export")
    public void exportTradeDetail(
            HttpServletResponse response,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endTime,
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) String tradeType
    ) {
        reportService.exportTradeDetail(response, startTime, endTime, memberId, tradeType);
    }

    /**
     * 分页查询会员（支持多条件搜索）
     */
    @PostMapping("/pageQuery")
    public Result pageQuery(@RequestBody MemberPageQueryDTO queryDTO) {
        IPage<MemberInfo> pageResult = memberInfoService.pageQuery(queryDTO);
        return new Result(200, "分页查询会员成功", pageResult);
    }
}