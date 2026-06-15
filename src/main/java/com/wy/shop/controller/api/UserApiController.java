package com.wy.shop.controller.api;

import com.wy.shop.entity.Result;
import com.wy.shop.entity.User;
import com.wy.shop.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserApiController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<User> login(@RequestBody LoginRequest req, HttpSession session) {
        try {
            User user = userService.login(req.getUsername(), req.getPassword());
            session.setAttribute("loginUser", user);
            user.setPassword(null);   // 不把密码返回给前端
            return Result.success(user);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpSession session) {
        session.invalidate();
        return Result.success();
    }

    @GetMapping("/current")
    public Result<User> current(HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) return Result.error("未登录");
        user.setPassword(null);
        return Result.success(user);
    }

    @Data
    static class LoginRequest {
        private String username;
        private String password;
    }
}
