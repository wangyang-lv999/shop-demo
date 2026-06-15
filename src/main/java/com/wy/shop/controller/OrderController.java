package com.wy.shop.controller;

import com.wy.shop.entity.Order;
import com.wy.shop.entity.User;
import com.wy.shop.service.OrderService;
import com.wy.shop.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;
    @Autowired
    private UserService userService;

    @GetMapping("/list")
    public String list(HttpSession session, Model model) {
        User loginUser = (User) session.getAttribute("loginUser");
        List<Order> orders = orderService.getMyOrders(loginUser.getUserId());
        model.addAttribute("orders", orders);
        return "order/list";
    }

    @GetMapping("/detail/{orderId}")
    public String detail(@PathVariable Long orderId, HttpSession session,
                         Model model, RedirectAttributes ra) {
        User loginUser = (User) session.getAttribute("loginUser");
        Order order = orderService.getById(orderId);
        if (order == null || !order.getUserId().equals(loginUser.getUserId())) {
            ra.addFlashAttribute("error", "订单不存在");
            return "redirect:/order/list";
        }
        model.addAttribute("order", order);
        return "order/detail";
    }

    @PostMapping("/create")
    public String create(@RequestParam Long cartId, HttpSession session,
                         RedirectAttributes ra) {
        User loginUser = (User) session.getAttribute("loginUser");
        try {
            Order order = orderService.createOrderFromCart(loginUser.getUserId(), cartId);
            ra.addFlashAttribute("success", "下单成功！订单号：" + order.getOrderNo());
            return "redirect:/order/detail/" + order.getOrderId();
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/cart";
        }
    }

    @PostMapping("/pay/{orderId}")
    public String pay(@PathVariable Long orderId, HttpSession session,
                      RedirectAttributes ra) {
        User loginUser = (User) session.getAttribute("loginUser");
        try {
            orderService.payOrder(orderId, loginUser.getUserId());
            // 支付成功后刷新 session 中的余额（让导航栏余额显示最新值）
            session.setAttribute("loginUser", userService.getById(loginUser.getUserId()));
            ra.addFlashAttribute("success", "支付成功！");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/order/detail/" + orderId;
    }

    @PostMapping("/cancel/{orderId}")
    public String cancel(@PathVariable Long orderId, HttpSession session,
                         RedirectAttributes ra) {
        User loginUser = (User) session.getAttribute("loginUser");
        try {
            orderService.cancelOrder(orderId, loginUser.getUserId());
            ra.addFlashAttribute("success", "订单已取消");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/order/list";
    }
}
