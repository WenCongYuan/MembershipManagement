package com.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 课程实体类（对应course表）
 */
@Data
@TableName("course") // 关联数据库表名
public class Course {
    @TableId(type = IdType.AUTO)
    private Long id; // 课程ID
    private String courseName; // 课程名
    private Long coachId; // 教练ID
    private String coachName; // 教练姓名
    private String time; // 上课时间
    private BigDecimal price; // 课程价格
    private Integer maxNum; // 最大人数
    private Integer remainNum; // 剩余名额
}