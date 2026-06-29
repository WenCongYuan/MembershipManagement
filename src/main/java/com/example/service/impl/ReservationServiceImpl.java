package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.entity.Course;
import com.example.entity.Reservation;
import com.example.mapper.ReservationMapper;
import com.example.service.CourseService;
import com.example.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Date;


@Service
public class ReservationServiceImpl extends ServiceImpl<ReservationMapper, Reservation> implements ReservationService {

    @Autowired
    private CourseService courseService;

    @Override
    public List<Map<String, Object>> listAllReservationsWithDetail() {
        return baseMapper.selectAllReservationsWithDetail();
    }

    /**
     *课程预约
     */
    @Override
    @Transactional
    public boolean adminCancelReservation(Long reservationId) {
        //  查询预约记录
        Reservation reservation = getById(reservationId);
        if (reservation == null || reservation.getStatus() == 0) {
            return false; // 预约不存在或已取消
        }

        //  恢复课程剩余名额
        Course course = courseService.getById(reservation.getCourseId());
        if (course != null) {
            course.setRemainNum(course.getRemainNum() + 1);
            courseService.updateById(course);
        }

        //  更新预约状态为取消（0=取消，1=已预约）
        reservation.setStatus(0);
        return updateById(reservation);
    }

    /**
     * 场地预约业务实现
     */
    private static final List<String> TIME_SLOTS = Arrays.asList(
            "09:00-11:00", "11:00-13:00", "13:00-15:00",
            "15:00-17:00", "17:00-19:00", "19:00-21:00"
    );

    @Override
    public List<String> getDefaultTimeSlots() {
        return TIME_SLOTS;
    }

    @Override
    public List<Reservation> getMyVenueReservations(Long userId) {
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getUserId, userId)
                .eq(Reservation::getReserveType, "VENUE")
                .orderByDesc(Reservation::getReservationTime);
        return list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean bookVenue(Long userId, String reserveDate, String timeSlot) {
        // 校验时段是否合法
        if (!TIME_SLOTS.contains(timeSlot)) {
            throw new RuntimeException("无效的预约时段");
        }
        // 校验重复预约
        LambdaQueryWrapper<Reservation> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(Reservation::getUserId, userId)
                .eq(Reservation::getReserveType, "VENUE")
                .eq(Reservation::getReserveDate, reserveDate)
                .eq(Reservation::getTimeSlot, timeSlot)
                .eq(Reservation::getStatus, 1);
        if (count(checkWrapper) > 0) {
            throw new RuntimeException("该时段已预约，不可重复预约");
        }
        // 新增预约
        Reservation reservation = new Reservation();
        reservation.setUserId(userId);
        reservation.setReserveType("VENUE");
        reservation.setReserveDate(reserveDate);
        reservation.setTimeSlot(timeSlot);
        reservation.setStatus(1);
        reservation.setReservationTime(new Date());
        return save(reservation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelVenueReservation(Long reservationId, Long userId) {
        Reservation reservation = getById(reservationId);
        if (reservation == null || !reservation.getUserId().equals(userId)) {
            throw new RuntimeException("无权取消该预约");
        }
        if (reservation.getStatus() == 0) {
            throw new RuntimeException("预约已取消");
        }
        reservation.setStatus(0);
        return updateById(reservation);
    }


}