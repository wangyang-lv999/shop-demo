package com.wy.shop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName   // 对应 sys_product
public class Product {

    @TableId(type = IdType.AUTO)
    private Long productId;

    private String productName;
    private BigDecimal price;
    private String coverImages;   // 封面图URL，JSON数组格式存储
    private String detail;
    private Integer stock;
    private String description;
    private Integer status;       // 1=上架 0=下架
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}