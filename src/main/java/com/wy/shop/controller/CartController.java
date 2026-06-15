package com.wy.shop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CartController {

    @GetMapping("/cart")
    public String cart() {
        // 拦截器已处理未登录，数据由页面内 AJAX 加载
        return "cart";
    }
}
