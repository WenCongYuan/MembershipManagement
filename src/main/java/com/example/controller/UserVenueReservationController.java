package com.example.controller;

import com.example.common.Result;
import com.example.entity.Reservation;
import com.example.entity.SysUser;
import com.example.service.ReservationService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/user/venue")
@CrossOrigin(origins = "http://127.0.0.1:5500", allowCredentials = "true")
public class UserVenueReservationController {

    @Resource
    private ReservationService reservationService;

    // 🔥 直接注入 UserController
    @Resource
    private UserController userController;

    /**
     * 获取可预约时段
     */
    @GetMapping("/slots")
    public Result<List<String>> getTimeSlots() {
        return Result.success("获取成功", reservationService.getDefaultTimeSlots());
    }

    /**
     * 查询我的场地预约
     */
    @GetMapping("/my")
    public Result<List<Reservation>> getMyReservation(HttpServletRequest request) {
        SysUser user = userController.getCurrentUserByCookie(request);
        if (user == null) {
            return Result.unauthorized("请先登录");
        }
        List<Reservation> list = reservationService.getMyVenueReservations(user.getId());
        return Result.success("查询成功", list);
    }

    /**
     * 预约场地
     */
    @PostMapping("/book")
    public Result<?> bookVenue(HttpServletRequest request,
                               @RequestParam String reserveDate,
                               @RequestParam String timeSlot) {
        SysUser user = userController.getCurrentUserByCookie(request);
        if (user == null) {
            return Result.unauthorized("请先登录");
        }
        try {
            reservationService.bookVenue(user.getId(), reserveDate, timeSlot);
            return Result.success("预约成功");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 取消场地预约
     */
    @PostMapping("/cancel/{id}")
    public Result<?> cancelVenue(HttpServletRequest request, @PathVariable Long id) {
        SysUser user = userController.getCurrentUserByCookie(request);
        if (user == null) {
            return Result.unauthorized("请先登录");
        }
        try {
            reservationService.cancelVenueReservation(id, user.getId());
            return Result.success("取消成功");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}