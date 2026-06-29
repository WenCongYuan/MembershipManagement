package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.Course;
import org.apache.ibatis.annotations.Mapper;

/**
 * 课程Mapper（关联数据库表）
 */
@Mapper
public interface CourseMapper extends BaseMapper<Course> {
}