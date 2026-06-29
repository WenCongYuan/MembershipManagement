package com.example.controller;

import com.example.common.Result;
import com.example.entity.Course;
import com.example.service.CourseService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商家/管理员课程管理控制器（创建/修改课程）
 * 路径前缀/merchant/course，自动被PermissionInterceptor拦截（仅管理员可访问）
 */
@RestController
@RequestMapping("/merchant/course")
@CrossOrigin(origins = "http://127.0.0.1:5500", allowCredentials = "true")
public class MerchantCourseController {

    private final CourseService courseService;


    public MerchantCourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    /**
     * 1. 管理员查询所有课程（用于列表展示）
     */
    @GetMapping("/list")
    public Result<List<Course>> listAllCourses() {
        try {
            List<Course> courseList = courseService.list();
            return Result.success("查询课程列表成功", courseList);
        } catch (Exception e) {
            // 服务器异常（如数据库连接失败）→ 保留500
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 2. 管理员创建课程（自动设置剩余名额=最大人数）
     */
    @PostMapping("/create")
    public Result<String> createCourse(@RequestBody Course course) {
        try {
            // 基础参数校验 → 客户端错误（400）→ badRequest
            if (course.getCourseName() == null || course.getCourseName().trim().isEmpty()) {
                return Result.badRequest("课程名称不能为空");
            }
            if (course.getCoachName() == null || course.getCoachName().trim().isEmpty()) {
                return Result.badRequest("教练姓名不能为空");
            }
            if (course.getTime() == null || course.getTime().trim().isEmpty()) {
                return Result.badRequest("上课时间不能为空");
            }
            if (course.getPrice() == null || course.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                return Result.badRequest("课程价格必须大于0");
            }
            if (course.getMaxNum() == null || course.getMaxNum() <= 0) {
                return Result.badRequest("最大人数必须大于0");
            }

            // 自动设置剩余名额=最大人数（新课程无预约）
            course.setRemainNum(course.getMaxNum());
            boolean success = courseService.save(course);
            if (success) {
                return Result.success("课程创建成功");
            } else {
                // 保存失败（如数据库写入异常）→ 服务器错误（500）
                return Result.error("课程创建失败");
            }
        } catch (Exception e) {
            // 未知异常 → 服务器错误（500）
            return Result.error("创建失败：" + e.getMessage());
        }
    }

    /**
     * 3. 管理员修改课程（校验最大人数修改逻辑）
     */
    @PostMapping("/update")
    public Result<String> updateCourse(@RequestBody Course course) {
        try {
            // 校验课程ID → 客户端参数错误（400）→ badRequest
            if (course.getId() == null) {
                return Result.badRequest("课程ID不能为空"); // 原：Result.error → 改为badRequest
            }
            // 基础参数校验 → 客户端错误（400）→ badRequest
            if (course.getCourseName() == null || course.getCourseName().trim().isEmpty()) {
                return Result.badRequest("课程名称不能为空");
            }
            if (course.getCoachName() == null || course.getCoachName().trim().isEmpty()) {
                return Result.badRequest("教练姓名不能为空");
            }
            if (course.getTime() == null || course.getTime().trim().isEmpty()) {
                return Result.badRequest("上课时间不能为空");
            }
            if (course.getPrice() == null || course.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                return Result.badRequest("课程价格必须大于0");
            }
            if (course.getMaxNum() == null || course.getMaxNum() <= 0) {
                return Result.badRequest("最大人数必须大于0");
            }

            // 校验：修改后的最大人数不能小于当前剩余名额 → 客户端错误（400）→ badRequest
            Course oldCourse = courseService.getById(course.getId());
            if (oldCourse != null && course.getMaxNum() < oldCourse.getRemainNum()) {
                return Result.badRequest("修改后的最大人数不能小于当前剩余名额（当前剩余：" + oldCourse.getRemainNum() + "）");
            }

            if (oldCourse != null && !course.getMaxNum().equals(oldCourse.getMaxNum())) {
                int usedNum = oldCourse.getMaxNum() - oldCourse.getRemainNum(); // 已预约人数
                course.setRemainNum(course.getMaxNum() - usedNum);
            }

            boolean success = courseService.updateById(course);
            if (success) {
                return Result.success("课程修改成功");
            } else {
                // 修改失败（课程不存在/参数错误）→ 客户端错误（400）→ badRequest
                return Result.badRequest("课程修改失败（课程不存在或参数错误）");
            }
        } catch (Exception e) {
            // 未知异常 → 服务器错误（500）
            return Result.error("修改失败：" + e.getMessage());
        }
    }

    /**
     * 4. 管理员查询单个课程（用于编辑回显）
     */
    @GetMapping("/{id}")
    public Result<Course> getCourseById(@PathVariable Long id) {
        try {
            Course course = courseService.getById(id);
            if (course != null) {
                return Result.success("查询课程详情成功", course);
            } else {
                // 课程不存在 → 客户端传错ID（400）→ badRequest
                return Result.badRequest("课程不存在");
            }
        } catch (Exception e) {
            // 服务器异常 → 500
            return Result.error("查询失败：" + e.getMessage());
        }
    }
}