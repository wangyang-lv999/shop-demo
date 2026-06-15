package com.wy.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.wy.shop.entity.Order;
import com.wy.shop.entity.Product;
import com.wy.shop.entity.User;
import com.wy.shop.service.OrderService;
import com.wy.shop.service.ProductService;
import com.wy.shop.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private UserService userService;
    @Autowired private ProductService productService;
    @Autowired private OrderService orderService;

    // ===================== 登录 =====================

    @GetMapping("/login")
    public String loginPage() { return "admin/login"; }

    @PostMapping("/doLogin")
    public String doLogin(String username, String password,
                          HttpSession session, Model model) {
        try {
            User user = userService.login(username, password);
            if (!"admin".equals(user.getRole())) {
                model.addAttribute("error", "无管理员权限");
                return "admin/login";
            }
            session.setAttribute("adminUser", user);
            return "redirect:/admin/";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "admin/login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute("adminUser");
        return "redirect:/admin/login";
    }

    // ===================== 首页 =====================

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("userCount",    userService.count());
        model.addAttribute("productCount", productService.count());
        model.addAttribute("orderCount",   orderService.count());
        return "admin/index";
    }

    // ===================== 用户管理 =====================

    @GetMapping("/user/list")
    public String userList(Model model) {
        List<User> users = userService.list(
                new QueryWrapper<User>().orderByDesc("create_time"));
        model.addAttribute("users", users);
        return "admin/user/list";
    }

    // 启用/禁用用户
    @PostMapping("/user/toggle/{userId}")
    public String toggleUser(@PathVariable Long userId, RedirectAttributes ra) {
        User user = userService.getById(userId);
        if (user == null) { ra.addFlashAttribute("error", "用户不存在"); return "redirect:/admin/user/list"; }
        user.setStatus(user.getStatus() == 1 ? 0 : 1);
        userService.updateById(user);
        ra.addFlashAttribute("success", "操作成功");
        return "redirect:/admin/user/list";
    }

    // ===================== 商品管理 =====================

    @GetMapping("/product/list")
    public String productList(Model model) {
        model.addAttribute("products", productService.list(
                new QueryWrapper<Product>().orderByDesc("create_time")));
        return "admin/product/list";
    }

    @GetMapping("/product/add")
    public String addProductPage(Model model) {
        model.addAttribute("product", new Product());
        return "admin/product/add";
    }

    @PostMapping("/product/add")
    public String addProduct(@ModelAttribute Product product,
                             @RequestParam("coverFile") MultipartFile coverFile,
                             RedirectAttributes ra) throws IOException {
        // 如果上传了封面图，处理成 JSON 数组格式存入 coverImages
        if (coverFile != null && !coverFile.isEmpty()) {
            String url = productService.uploadCover(coverFile);
            product.setCoverImages("[\"" + url + "\"]");
        }
        product.setStatus(1);
        productService.save(product);
        ra.addFlashAttribute("success", "商品添加成功");
        return "redirect:/admin/product/list";
    }

    // 编辑商品页
    @GetMapping("/product/edit/{productId}")
    public String editProductPage(@PathVariable Long productId, Model model, RedirectAttributes ra) {
        Product p = productService.getById(productId);
        if (p == null) { ra.addFlashAttribute("error", "商品不存在"); return "redirect:/admin/product/list"; }
        model.addAttribute("product", p);
        return "admin/product/edit";
    }

    // 保存编辑
    @PostMapping("/product/edit/{productId}")
    public String editProduct(@PathVariable Long productId,
                              @ModelAttribute Product product,
                              @RequestParam("coverFile") MultipartFile coverFile,
                              RedirectAttributes ra) throws IOException {
        Product existing = productService.getById(productId);
        if (existing == null) { ra.addFlashAttribute("error", "商品不存在"); return "redirect:/admin/product/list"; }
        // 如果上传了新封面图才替换，否则保留原图
        if (coverFile != null && !coverFile.isEmpty()) {
            String url = productService.uploadCover(coverFile);
            existing.setCoverImages("[\"" + url + "\"]");
        }
        existing.setProductName(product.getProductName());
        existing.setPrice(product.getPrice());
        existing.setStock(product.getStock());
        existing.setDescription(product.getDescription());
        productService.updateById(existing);
        ra.addFlashAttribute("success", "商品修改成功");
        return "redirect:/admin/product/list";
    }

    // 上架/下架商品
    @PostMapping("/product/toggle/{productId}")
    public String toggleProduct(@PathVariable Long productId, RedirectAttributes ra) {
        Product p = productService.getById(productId);
        if (p == null) { ra.addFlashAttribute("error", "商品不存在"); return "redirect:/admin/product/list"; }
        p.setStatus(p.getStatus() == 1 ? 0 : 1);
        productService.updateById(p);
        ra.addFlashAttribute("success", "操作成功");
        return "redirect:/admin/product/list";
    }

    // ===================== 订单管理 =====================

    @GetMapping("/order/list")
    public String orderList(Model model) {
        model.addAttribute("orders", orderService.list(
                new QueryWrapper<Order>().orderByDesc("create_time")));
        return "admin/order/list";
    }
}
