package com.wy.shop.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wy.shop.entity.Cart;
import com.wy.shop.entity.Product;
import com.wy.shop.mapper.CartMapper;
import com.wy.shop.service.CartService;
import com.wy.shop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class CartServiceImpl extends ServiceImpl<CartMapper, Cart> implements CartService {

    @Autowired
    private ProductService productService;

    @Override
    public void addToCart(Long userId, Long productId) {
        Product product = productService.getById(productId);
        if (product == null || product.getStatus() != 1)
            throw new RuntimeException("商品不存在或已下架");

        Cart existing = getOne(new QueryWrapper<Cart>()
                .eq("user_id", userId).eq("product_id", productId));
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + 1);
            updateById(existing);
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(productId);
            cart.setQuantity(1);
            save(cart);
        }
    }

    @Override
    public void updateQuantity(Long cartId, Long userId, Integer quantity) {
        Cart cart = getById(cartId);
        if (cart == null || !cart.getUserId().equals(userId))
            throw new RuntimeException("购物车记录不存在");
        if (quantity <= 0) {
            removeById(cartId);
        } else {
            cart.setQuantity(quantity);
            updateById(cart);
        }
    }

    @Override
    public void removeItem(Long cartId, Long userId) {
        Cart cart = getById(cartId);
        if (cart == null || !cart.getUserId().equals(userId))
            throw new RuntimeException("购物车记录不存在");
        removeById(cartId);
    }

    @Override
    public List<Map<String, Object>> getCartItems(Long userId) {
        List<Cart> carts = list(new QueryWrapper<Cart>()
                .eq("user_id", userId).orderByDesc("create_time"));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Cart cart : carts) {
            Product p = productService.getById(cart.getProductId());
            if (p == null) continue;
            Map<String, Object> item = new HashMap<>();
            item.put("cartId",      cart.getCartId());
            item.put("productId",   p.getProductId());
            item.put("productName", p.getProductName());
            item.put("price",       p.getPrice());
            item.put("quantity",    cart.getQuantity());
            item.put("cover",       firstCover(p.getCoverImages()));
            item.put("subtotal",    p.getPrice().multiply(new BigDecimal(cart.getQuantity())));
            result.add(item);
        }
        return result;
    }

    @Override
    public int getCartCount(Long userId) {
        return Math.toIntExact(count(new QueryWrapper<Cart>().eq("user_id", userId)));
    }

    private String firstCover(String json) {
        if (json == null || json.isEmpty()) return "/images/default-product.png";
        try {
            List<String> list = JSON.parseArray(json, String.class);
            return list.isEmpty() ? "/images/default-product.png" : list.get(0);
        } catch (Exception e) {
            return "/images/default-product.png";
        }
    }
}
