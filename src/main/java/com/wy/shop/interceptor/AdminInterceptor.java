package com.wy.shop.interceptor;

import com.wy.shop.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 后台管理员拦截器
 * 在 LoginInterceptor 的基础上多加一步：检查角色是否为 admin
 */
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        // 先检查后台专用的 adminUser session
        User admin = (User) request.getSession().getAttribute("adminUser");
        if (admin == null || !"admin".equals(admin.getRole())) {
            response.sendRedirect("/admin/login");
            return false;
        }
        return true;
    }
}