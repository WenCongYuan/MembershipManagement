package com.example.dto;

import lombok.Data;

/**
 * 会员等级数量DTO（用于饼图）
 */
@Data
public class LevelCountDTO {
    private String level; // 等级（普通/银卡/VIP）
    private Integer count; // 数量
}