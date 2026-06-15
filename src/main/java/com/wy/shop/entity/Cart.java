package com.wy.shop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName   // 对应 sys_cart
public class Cart {

    @TableId(type = IdType.AUTO)
    private Long cartId;

    private Long userId;
    private Long productId;
    private Integer quantity;
    private LocalDateTime createTime;
}
