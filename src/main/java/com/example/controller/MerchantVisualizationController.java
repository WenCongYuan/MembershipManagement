package com.example.controller;

import com.example.common.Result;
import com.example.service.VisualizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 商家端-数据可视化控制器（6维度统计）
 */
@RestController
@RequestMapping("/merchant/visualization")
@RequiredArgsConstructor
public class MerchantVisualizationController {

    private final VisualizationService visualizationService;

    /**
     * 统计所有6个维度的数据
     */
    @GetMapping("/statAll")
    public Result getStatAllData() {
        try {
            Map<String, Object> result = visualizationService.getStatAllData();
            return new Result(200, "查询成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new Result(500, "查询失败", null);
        }
    }
}
