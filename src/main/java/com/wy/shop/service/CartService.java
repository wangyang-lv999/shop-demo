package com.wy.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wy.shop.entity.Cart;
import java.util.List;
import java.util.Map;

public interface CartService extends IService<Cart> {
    void addToCart(Long userId, Long productId);
    void updateQuantity(Long cartId, Long userId, Integer quantity);
    void removeItem(Long cartId, Long userId);
    List<Map<String, Object>> getCartItems(Long userId);
    int getCartCount(Long userId);
}
