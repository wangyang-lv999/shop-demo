package com.wy.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.wy.shop.entity.Product;
import com.wy.shop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class SearchController {

    @Autowired
    private ProductService productService;

    @GetMapping("/search")
    public String search(@RequestParam(defaultValue = "") String keyword, Model model) {
        List<Product> products = productService.list(
                new QueryWrapper<Product>()
                        .eq("status", 1)
                        .like(!"".equals(keyword.trim()), "product_name", keyword.trim())
                        .orderByDesc("create_time")
        );
        model.addAttribute("products", products);
        model.addAttribute("keyword", keyword);
        return "search";
    }
}
