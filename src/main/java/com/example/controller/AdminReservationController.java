package com.example.controller;

import com.example.common.Result;
import com.example.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/merchant/reservation")
@CrossOrigin(origins = "http://127.0.0.1:5500", allowCredentials = "true")
public class AdminReservationController {

    @Autowired
    private ReservationService reservationService;

    // 查询所有预约记录（管理员）
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> listAllReservations(HttpServletRequest request) {
        try {
            List<Map<String, Object>> list = reservationService.listAllReservationsWithDetail();
            return Result.success("查询成功", list);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    // 管理员取消预约
    @PostMapping("/cancel/{id}")
    public Result<String> cancelReservation(@PathVariable Long id) {
        try {
            boolean success = reservationService.adminCancelReservation(id);
            if (success) {
                return Result.success("取消预约成功");
            } else {
                return Result.error("取消失败：预约不存在或已取消");
            }
        } catch (Exception e) {
            return Result.error("取消失败：" + e.getMessage());
        }
    }
}