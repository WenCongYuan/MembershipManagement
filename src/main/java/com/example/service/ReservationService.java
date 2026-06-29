package com.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.entity.Reservation;

import java.util.List;
import java.util.Map;

/**
 * 预约服务接口
 */
public interface ReservationService extends IService<Reservation> {
    // 查询所有预约的详细信息（关联课程+会员）
    List<Map<String, Object>> listAllReservationsWithDetail();
    // 管理员取消预约（恢复课程名额）
    boolean adminCancelReservation(Long reservationId);
    // 获取固定场地时段（9:00-21:00，每2小时一场）
    List<String> getDefaultTimeSlots();

    // 查询当前用户的所有场地预约
    List<Reservation> getMyVenueReservations(Long userId);

    // 用户预约场地
    boolean bookVenue(Long userId, String reserveDate, String timeSlot);

    // 用户取消场地预约
    boolean cancelVenueReservation(Long reservationId, Long userId);
}