package com.wy.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wy.shop.entity.Order;
import java.util.List;

public interface OrderService extends IService<Order> {
    Order createOrderFromCart(Long userId, Long cartId);
    void payOrder(Long orderId, Long userId);   // 余额支付
    void cancelOrder(Long orderId, Long userId);
    List<Order> getMyOrders(Long userId);
}
