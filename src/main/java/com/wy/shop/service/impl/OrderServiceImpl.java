package com.wy.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wy.shop.entity.Cart;
import com.wy.shop.entity.Order;
import com.wy.shop.entity.Product;
import com.wy.shop.entity.User;
import com.wy.shop.mapper.OrderMapper;
import com.wy.shop.service.CartService;
import com.wy.shop.service.OrderService;
import com.wy.shop.service.ProductService;
import com.wy.shop.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Autowired private CartService cartService;
    @Autowired private ProductService productService;
    @Autowired private UserService userService;

    @Override
    @Transactional  // 下单 + 扣库存必须同时成功，否则一起回滚
    public Order createOrderFromCart(Long userId, Long cartId) {
        // 1. 验证购物车
        Cart cart = cartService.getById(cartId);
        if (cart == null || !cart.getUserId().equals(userId))
            throw new RuntimeException("购物车记录不存在");

        // 2. 验证商品
        Product product = productService.getById(cart.getProductId());
        if (product == null || product.getStatus() != 1)
            throw new RuntimeException("商品不存在或已下架");

        // 3. 原子扣库存（WHERE stock >= 购买数量，防超卖）
        boolean ok = productService.update(
                new UpdateWrapper<Product>()
                        .eq("product_id", product.getProductId())
                        .ge("stock", cart.getQuantity())
                        .setSql("stock = stock - " + cart.getQuantity())
        );
        if (!ok) throw new RuntimeException("库存不足，请刷新后重试");

        // 4. 生成订单，记录价格快照
        Order order = new Order();
        order.setOrderNo(makeOrderNo());
        order.setUserId(userId);
        order.setProductId(product.getProductId());
        order.setProductName(product.getProductName()); // 快照
        order.setPrice(product.getPrice());             // 快照
        order.setQuantity(cart.getQuantity());
        order.setTotalPrice(product.getPrice().multiply(new BigDecimal(cart.getQuantity())));
        order.setStatus(0);
        order.setCreateTime(LocalDateTime.now());
        save(order);

        // 5. 删除购物车记录
        cartService.removeById(cartId);
        return order;
    }

    @Override
    @Transactional  // 扣余额 + 更新订单状态，必须同时成功
    public void payOrder(Long orderId, Long userId) {
        // 1. 验证订单归属
        Order order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId))
            throw new RuntimeException("订单不存在");
        if (order.getStatus() != 0)
            throw new RuntimeException("该订单不是待付款状态");

        // 2. 原子扣余额（WHERE balance >= totalPrice，余额不足时影响行数为0）
        boolean ok = userService.update(
                new UpdateWrapper<User>()
                        .eq("user_id", userId)
                        .ge("balance", order.getTotalPrice())
                        .setSql("balance = balance - " + order.getTotalPrice())
        );
        if (!ok) throw new RuntimeException("余额不足，请充值后再支付");

        // 3. 更新订单状态为已付款
        order.setStatus(1);
        updateById(order);
    }

    @Override
    @Transactional
    public void cancelOrder(Long orderId, Long userId) {
        Order order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId))
            throw new RuntimeException("订单不存在");
        if (order.getStatus() == 2)
            throw new RuntimeException("订单已取消");

        // 库存回滚
        productService.update(new UpdateWrapper<Product>()
                .eq("product_id", order.getProductId())
                .setSql("stock = stock + " + order.getQuantity()));

        order.setStatus(2);
        updateById(order);
    }

    @Override
    public List<Order> getMyOrders(Long userId) {
        return list(new QueryWrapper<Order>()
                .eq("user_id", userId).orderByDesc("create_time"));
    }

    private String makeOrderNo() {
        String t = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return t + (new Random().nextInt(9000) + 1000);
    }
}
