package com.example.constant;

/**
 * 权限常量
 */
public class PermissionConstant {
    // 角色类型
    public static final String ROLE_ADMIN = "admin"; // 超级管理员
    public static final String ROLE_OPERATOR = "operator"; // 普通操作员

    // 需要管理员权限的接口标识
    public static final String PERMISSION_DELETE_MEMBER = "delete_member"; // 删除会员
    public static final String PERMISSION_UPDATE_DISCOUNT = "update_discount"; // 修改折扣
    public static final String PERMISSION_MANAGE_ADMIN = "manage_admin"; // 管理管理员账号
}