package com.wy.shop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName   // 对应 sys_order
public class Order {

    @TableId(type = IdType.AUTO)
    private Long orderId;

    private String orderNo;        // 订单编号：yyyyMMddHHmmss + 4位随机数
    private Long userId;
    private Long productId;
    private String productName;    // 商品名快照（下单时复制，与商品表解耦）
    private BigDecimal price;      // 单价快照
    private Integer quantity;
    private BigDecimal totalPrice; // 总价 = price × quantity
    private Integer status;        // 0=待付款  1=已付款  2=已取消
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
