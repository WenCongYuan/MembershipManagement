package com.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

/**
 * 预约实体类（对应reservation表）
 */
@Data
@TableName("reservation") // 关联数据库表名
public class Reservation {
    @TableId(type = IdType.AUTO)
    private Long id; // 预约ID

    @TableField("user_id") // 明确映射数据库的user_id字段
    private Long userId; // 预约用户ID

    @TableField("course_id") // 明确映射数据库的course_id字段
    private Long courseId; // 预约课程ID

    @TableField("reservation_time")
    private Date reservationTime; // 预约时间

    @TableField("status")
    private Integer status; // 预约状态（1-已预约，0-取消）

    @TableField("reserve_type")
    private String reserveType; // 预约类型：COURSE/VENUE

    @TableField("reserve_date")
    private String reserveDate; // 预约日期（yyyy-MM-dd）

    @TableField("time_slot")
    private String timeSlot; // 预约时段（09:00-11:00）
}