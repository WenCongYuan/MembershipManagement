package com.example.service;

import com.example.dto.DashboardDTO;
import com.example.dto.LevelCountDTO;
import com.example.dto.TrendDataDTO;
import java.util.Date;
import java.util.List;
import java.util.Map;

public interface VisualizationService {
    /**
     * 获取充值/消费趋势数据（按日统计）
     */
    List<TrendDataDTO> getTrendData(Date startTime, Date endTime);

    /**
     * 获取会员等级分布数据
     */
    List<LevelCountDTO> getLevelCountData();

    /**
     * 获取运营看板数据
     */
    DashboardDTO getDashboardData();

    /**
     * 获取6维度可视化统计数据（供前端 ECharts 使用）
     */
    Map<String, Object> getStatAllData();
}