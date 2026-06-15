package com.wy.shop.controller.api;

import com.wy.shop.entity.Result;
import com.wy.shop.entity.User;
import com.wy.shop.service.CartService;
import jakarta.servlet.http.HttpSession;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartApiController {

    @Autowired
    private CartService cartService;

    @PostMapping("/add")
    public Result<Void> add(@RequestBody AddReq req, HttpSession session) {
        User u = (User) session.getAttribute("loginUser");
        if (u == null) return Result.error("请先登录");
        try {
            cartService.addToCart(u.getUserId(), req.getProductId());
            return Result.success();
        } catch (RuntimeException e) { return Result.error(e.getMessage()); }
    }

    @PostMapping("/update")
    public Result<Void> update(@RequestBody UpdateReq req, HttpSession session) {
        User u = (User) session.getAttribute("loginUser");
        if (u == null) return Result.error("请先登录");
        try {
            cartService.updateQuantity(req.getCartId(), u.getUserId(), req.getQuantity());
            return Result.success();
        } catch (RuntimeException e) { return Result.error(e.getMessage()); }
    }

    @PostMapping("/remove")
    public Result<Void> remove(@RequestBody RemoveReq req, HttpSession session) {
        User u = (User) session.getAttribute("loginUser");
        if (u == null) return Result.error("请先登录");
        try {
            cartService.removeItem(req.getCartId(), u.getUserId());
            return Result.success();
        } catch (RuntimeException e) { return Result.error(e.getMessage()); }
    }

    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list(HttpSession session) {
        User u = (User) session.getAttribute("loginUser");
        if (u == null) return Result.error("请先登录");
        return Result.success(cartService.getCartItems(u.getUserId()));
    }

    @GetMapping("/count")
    public Result<Integer> count(HttpSession session) {
        User u = (User) session.getAttribute("loginUser");
        if (u == null) return Result.success(0);
        return Result.success(cartService.getCartCount(u.getUserId()));
    }

    @Data static class AddReq    { private Long productId; }
    @Data static class UpdateReq { private Long cartId; private Integer quantity; }
    @Data static class RemoveReq { private Long cartId; }
}
