package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.Reservation;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;

@Repository
public interface ReservationMapper extends BaseMapper<Reservation> {
    @Select("SELECT r.id, r.user_id, r.course_id, r.reservation_time, r.status, " +
            "r.reserve_type, r.reserve_date, r.time_slot, " +
            "c.course_name, c.coach_name, c.time as course_time, c.price, " +
            "m.name as member_name " +
            "FROM reservation r " +
            "LEFT JOIN course c ON r.course_id = c.id " +
            "LEFT JOIN member_info m ON r.user_id = m.user_id " +
            "ORDER BY r.reservation_time DESC")
    List<Map<String, Object>> selectAllReservationsWithDetail();
}