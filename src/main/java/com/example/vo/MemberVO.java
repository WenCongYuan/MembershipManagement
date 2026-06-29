package com.example.vo;

import com.example.entity.MemberInfo;
import com.example.entity.SysUser;
import lombok.Data;

/**
 * 会员VO：关联SysUser和MemberInfo
 */
@Data
public class MemberVO {
    // 基础用户信息
    private Long id;
    private String username;
    private String phone;
    private Integer status; // 1=正常，0=冻结

    // 会员扩展信息
    private MemberInfo memberInfo;
}