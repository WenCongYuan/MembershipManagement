package com.example.interceptor;

import com.example.constant.PermissionConstant;
import com.example.service.AdminUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * 权限拦截器：拦截需要权限的接口
 */
@Component
public class PermissionInterceptor implements HandlerInterceptor {

    @Autowired
    private AdminUserService adminUserService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 获取请求路径
        String requestURI = request.getRequestURI();
        HttpSession session = request.getSession();
        if (requestURI.startsWith("/superAdmin/")) {
            return true;
        }

        // 2. 无需拦截的接口（登录/静态资源）
        if (requestURI.contains("/merchant/admin/login") || requestURI.contains("/static")) {
            return true;
        }

        // 3. 未登录，返回401
        if (session.getAttribute("loginAdmin") == null) {
            response.setContentType("application/json;charset=utf-8");
            response.getWriter().write("{\"code\":401,\"msg\":\"请先登录\"}");
            return false;
        }

        // 4. 权限校验（根据请求路径判断需要的权限）
        String permission = "";
        if (requestURI.contains("/merchant/member/delete")) {
            permission = PermissionConstant.PERMISSION_DELETE_MEMBER;
        } else if (requestURI.contains("/merchant/discount/update")) {
            permission = PermissionConstant.PERMISSION_UPDATE_DISCOUNT;
        } else if (requestURI.contains("/merchant/admin/add") || requestURI.contains("/merchant/admin/updatePwd")) {
            permission = PermissionConstant.PERMISSION_MANAGE_ADMIN;
        }

        // 5. 有需要校验的权限，且无权限时返回403
        if (StringUtils.hasText(permission) && !adminUserService.checkPermission(session, permission)) {
            response.setContentType("application/json;charset=utf-8");
            response.getWriter().write("{\"code\":403,\"msg\":\"权限不足\"}");
            return false;
        }

        // 6. 有权限，放行
        return true;
    }
}