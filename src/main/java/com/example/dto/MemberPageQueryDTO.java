package com.example.dto;

import lombok.Data;

/**
 * 会员分页查询入参DTO
 */
@Data
public class MemberPageQueryDTO {
    private Integer pageNum = 1; // 当前页码，默认1
    private Integer pageSize = 10; // 每页条数，默认10
    private Long memberId; // 会员ID（精准搜索）
    private String memberName; // 会员姓名（模糊搜索）
    private String memberLevel; // 会员等级（精准搜索，如：VIP/银卡/普通）
}