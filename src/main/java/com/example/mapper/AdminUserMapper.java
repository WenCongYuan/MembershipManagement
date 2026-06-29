package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.AdminUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AdminUserMapper extends BaseMapper<AdminUser> {
    /**
     * 根据用户名查询管理员（未删除）
     */
    @Select("SELECT * FROM admin_user WHERE username = #{username} AND deleted = 0 LIMIT 1")
    AdminUser selectByUsername(@Param("username") String username);

    // 新增：根据手机号查询管理员
    @Select("SELECT * FROM admin_user WHERE phone = #{phone} AND deleted = 0 LIMIT 1")
    AdminUser selectByPhone(@Param("phone") String phone);
}