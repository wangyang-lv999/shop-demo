package com.wy.shop.controller;

import com.wy.shop.entity.User;
import com.wy.shop.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String toLogin() { return "login"; }

    @PostMapping("/login")
    public String doLogin(String username, String password,
                          Model model, HttpSession session) {
        try {
            User user = userService.login(username, password);
            session.setAttribute("loginUser", user);
            return "redirect:/";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "login";
        }
    }

    @GetMapping("/register")
    public String toRegister(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(User user, Model model) {
        try {
            userService.register(user);
            return "redirect:/login";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("user", user);
            return "register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        User loginUser = (User) session.getAttribute("loginUser");
        model.addAttribute("user", userService.getById(loginUser.getUserId()));
        return "user/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@ModelAttribute User user,
                                @RequestParam("avatarFile") MultipartFile avatarFile,
                                HttpSession session, Model model) {
        try {
            userService.updateProfile(user, avatarFile);
            session.setAttribute("loginUser", userService.getById(user.getUserId()));
            model.addAttribute("success", true);
            model.addAttribute("message", "修改成功");
        } catch (Exception e) {
            model.addAttribute("success", false);
            model.addAttribute("message", "修改失败：" + e.getMessage());
        }
        model.addAttribute("user", userService.getById(user.getUserId()));
        return "user/profile";
    }
}
