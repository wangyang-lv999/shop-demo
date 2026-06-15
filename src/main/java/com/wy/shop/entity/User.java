package com.wy.shop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName   // 对应 sys_user（配置了 table-prefix: sys_）
public class User {

    @TableId(type = IdType.AUTO)
    private Long userId;

    private String username;
    private String password;
    private String nickname;
    private Integer age;
    private String email;
    private String avatar;
    private BigDecimal balance;  // 账户余额，用于模拟支付
    private String role;         // 'user'=普通用户  'admin'=管理员
    private Integer status;      // 1=启用 0=禁用
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}