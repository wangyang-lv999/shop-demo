package com.wy.shop.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录拦截器
 *
 * 实现 HandlerInterceptor 接口，只需重写 preHandle 方法即可。
 * 注意：这个类不需要加 @Component，因为我们在 WebConfig 中手动 new 并注册。
 */
public class LoginInterceptor implements HandlerInterceptor {

    /**
     * 在 Controller 方法执行【之前】调用。
     *
     * @param request  当前 HTTP 请求（可以获取 Session、请求参数等）
     * @param response 当前 HTTP 响应（可以重定向、写响应头等）
     * @param handler  即将执行的 Controller 方法（本例中不需要用到）
     * @return true = 放行，继续执行后续处理；false = 拦截，直接结束请求
     */
    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        // 从 Session 中取登录用户信息
        // 登录成功时，UserController 会执行：session.setAttribute("loginUser", user)
        Object loginUser = request.getSession().getAttribute("loginUser");

        if (loginUser == null) {
            // 未登录：重定向到登录页，并终止本次请求
            response.sendRedirect("/login");
            return false;
        }

        // 已登录：放行，请求继续流向 Controller
        return true;
    }
}
