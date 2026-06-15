package com.wy.shop.entity;

import lombok.Data;

/**
 * 全局统一响应结果
 * 所有 API 接口都返回这个格式，前端用 result.code 判断成功失败
 */
@Data
public class Result<T> {

    private Integer code;  // 200=成功，500=失败
    private String msg;    // 提示信息（注意是 msg，不是 message）
    private T data;        // 返回数据（泛型）

    public static <T> Result<T> success(T data) {
        Result<T> r = new Result<>();
        r.setCode(200);
        r.setMsg("操作成功");
        r.setData(data);
        return r;
    }

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> error(String msg) {
        Result<T> r = new Result<>();
        r.setCode(500);
        r.setMsg(msg);
        return r;
    }
}