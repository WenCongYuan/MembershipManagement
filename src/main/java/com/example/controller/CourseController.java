package com.example.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.example.common.Result;
import com.example.entity.Course;
import com.example.entity.Reservation;
import com.example.entity.SysUser;
import com.example.service.CourseService;
import com.example.service.MemberInfoService;
import com.example.service.ReservationService;
import com.example.service.SysUserService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/user/course")
@CrossOrigin(origins = "http://127.0.0.1:5500", allowCredentials = "true") // 跨域配置（和UserController一致）
public class CourseController {

    private final CourseService courseService;
    private final ReservationService reservationService;
    private final SysUserService sysUserService;
    private final MemberInfoService memberInfoService;

    public CourseController(CourseService courseService,
                            ReservationService reservationService,
                            SysUserService sysUserService,
                            MemberInfoService memberInfoService) {
        this.courseService = courseService;
        this.reservationService = reservationService;
        this.sysUserService = sysUserService;
        this.memberInfoService = memberInfoService;
    }

    // 查询所有可预约课程
    @RequestMapping("/list")
    public Result<List<Course>> getCourseList() {
        List<Course> courseList = courseService.list();
        return Result.success("查询成功", courseList);
    }

    // 预约接口
    @PostMapping("/reserve")
    public Result<String> reserveCourse(HttpServletRequest request,
                                        @RequestParam Long courseId,
                                        @RequestParam(required = false) String phone) { // 新增phone参数
        try {
            SysUser currentUser = getCurrentUserByCookie(request);
            // 兜底：Cookie失效时用手机号查普通用户（role=2）
            if (currentUser == null && phone != null && !phone.isEmpty()) {
                currentUser = sysUserService.getOne(new QueryWrapper<SysUser>()
                        .eq("phone", phone)
                        .eq("role", 2));
            }
            if (currentUser == null) {
                return Result.unauthorized("请先登录（或输入正确手机号）");
            }

            //会员卡校验
            boolean hasValidCard = memberInfoService.hasValidMemberCard(currentUser.getId());
            if (!hasValidCard) {
                return Result.error("未开通会员卡（银卡/金卡），无法预约课程，请先开通会员卡！");
            }

            Course course = courseService.getById(courseId);
            if (course == null) {
                return Result.error("课程不存在");
            }
            if (course.getRemainNum() <= 0) {
                return Result.error("该课程名额已约满");
            }

            QueryWrapper<Reservation> wrapper = new QueryWrapper<>();
            wrapper.eq("user_id", currentUser.getId())
                    .eq("course_id", courseId)
                    .eq("status", 1);
            if (reservationService.count(wrapper) > 0) {
                return Result.error("您已预约过该课程");
            }

            UpdateWrapper<Course> courseUpdate = new UpdateWrapper<>();
            courseUpdate.eq("id", courseId)
                    .set("remain_num", course.getRemainNum() - 1);
            courseService.update(courseUpdate);

            Reservation reservation = new Reservation();
            reservation.setUserId(currentUser.getId());
            reservation.setCourseId(courseId);
            reservation.setReservationTime(new Date());
            reservation.setStatus(1);
            reservationService.save(reservation);

            return Result.success("预约成功！剩余名额：" + (course.getRemainNum() - 1));
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("预约失败：" + e.getMessage());
        }
    }

    // 取消预约接口
    @PostMapping("/cancelReserve")
    public Result<String> cancelReserve(HttpServletRequest request,
                                        @RequestParam Long courseId,
                                        @RequestParam(required = false) String phone) {
        try {
            SysUser currentUser = getCurrentUserByCookie(request);
            // 兜底：Cookie失效时用手机号查普通用户（role=2）
            if (currentUser == null && phone != null && !phone.isEmpty()) {
                currentUser = sysUserService.getOne(new QueryWrapper<SysUser>()
                        .eq("phone", phone)
                        .eq("role", 2));
            }
            if (currentUser == null) {
                return Result.unauthorized("请先登录（或输入正确手机号）");
            }

            // 1. 查询用户该课程的有效预约
            QueryWrapper<Reservation> resWrapper = new QueryWrapper<>();
            resWrapper.eq("user_id", currentUser.getId())
                    .eq("course_id", courseId)
                    .eq("status", 1);
            Reservation reservation = reservationService.getOne(resWrapper);

            if (reservation == null) {
                return Result.error("未找到该预约记录");
            }

            // 2. 删除预约记录
            reservationService.removeById(reservation.getId());

            // 3. 恢复课程剩余名额
            Course course = courseService.getById(courseId);
            if (course != null) {
                UpdateWrapper<Course> courseUpdate = new UpdateWrapper<>();
                courseUpdate.eq("id", courseId)
                        .set("remain_num", course.getRemainNum() + 1);
                courseService.update(courseUpdate);
            }

            return Result.success("取消预约成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("取消预约失败：" + e.getMessage());
        }
    }

    // 3. 查询我的预约课程
    @GetMapping("/myReserve")
    public Result<List<Course>> getMyReserveCourses(HttpServletRequest request,
                                                    @RequestParam(required = false) String phone) {
        SysUser currentUser = getCurrentUserByCookie(request);
        if (currentUser == null && phone != null && !phone.isEmpty()) {
            currentUser = sysUserService.getOne(new QueryWrapper<SysUser>()
                    .eq("phone", phone)
                    .eq("role", 2));
        }
        if (currentUser == null) {
            return Result.unauthorized("请先登录（或输入正确手机号）");
        }
        // 查询当前用户有效预约（status=1）
        QueryWrapper<Reservation> resWrapper = new QueryWrapper<>();
        resWrapper.eq("user_id", currentUser.getId())
                .eq("status", 1);
        List<Reservation> reservations = reservationService.list(resWrapper);

        // 关联Course表获取课程详情
        List<Course> myCourses = new ArrayList<>();
        for (Reservation res : reservations) {
            Course course = courseService.getById(res.getCourseId());
            if (course != null) {
                myCourses.add(course);
            }
        }

        return Result.success("查询我的预约课程成功", myCourses);
    }

    // 4. 查询当前用户会员卡状态
    @GetMapping("/checkMemberCard")
    public Result<Boolean> checkMemberCard(HttpServletRequest request,
                                           @RequestParam(required = false) String phone) { // 新增phone参数
        SysUser currentUser = getCurrentUserByCookie(request);
        // 兜底：Cookie失效时用手机号查普通用户（role=2）
        if (currentUser == null && phone != null && !phone.isEmpty()) {
            currentUser = sysUserService.getOne(new QueryWrapper<SysUser>()
                    .eq("phone", phone)
                    .eq("role", 2));
        }
        if (currentUser == null) {
            return Result.unauthorized("请先登录（或输入正确手机号）");
        }
        boolean hasValidCard = memberInfoService.hasValidMemberCard(currentUser.getId());
        return Result.success("查询会员卡状态成功", hasValidCard);
    }

    // 统一Cookie解析逻辑
    private SysUser getCurrentUserByCookie(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return null;
        }
        // 改为解析username（和UserController保持一致）
        String username = null;
        for (javax.servlet.http.Cookie cookie : request.getCookies()) {
            if ("userToken".equals(cookie.getName())) {
                try { // 防止Cookie格式错误导致空指针
                    username = cookie.getValue().split("_")[0];
                } catch (Exception e) {
                    return null;
                }
                break;
            }
        }
        if (username == null) {
            return null;
        }
        // 按username+role=2查询（和UserController一致）
        return sysUserService.getOne(new QueryWrapper<SysUser>()
                .eq("username", username)
                .eq("role", 2));
    }
}