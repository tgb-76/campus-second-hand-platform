package com.campus.market.common;

/** 统一响应包装 */
public class Result<T> {
    public int code;       // 0成功 非0失败
    public String msg;
    public T data;

    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.code = 0; r.msg = "success"; r.data = data;
        return r;
    }

    public static <T> Result<T> fail(String msg) {
        Result<T> r = new Result<>();
        r.code = 1; r.msg = msg;
        return r;
    }
}
