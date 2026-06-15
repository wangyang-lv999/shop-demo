package com.wy.shop.controller;

import com.wy.shop.entity.Product;
import com.wy.shop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class IndexController {

    @Autowired
    private ProductService productService;

    @GetMapping("/")
    public String index() {
        // 首页商品通过 AJAX /api/product/list 加载，这里只跳转模板
        return "index";
    }

    @GetMapping("/product/{id}")
    public String detail(@PathVariable Long id, Model model, RedirectAttributes ra) {
        Product product = productService.getProductDetail(id);
        if (product == null) {
            ra.addFlashAttribute("error", "商品不存在或已下架");
            return "redirect:/";
        }
        model.addAttribute("product", product);
        return "detail";
    }
}
