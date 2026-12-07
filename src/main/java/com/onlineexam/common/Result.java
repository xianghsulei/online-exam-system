package com.onlineexam.common;

import lombok.Data;

/**
 * 统一接口返回格式
 * 所有接口都返回 {code, message, data} 结构，调用方按 code 判断成功与否
 */
@Data
public class Result<T> {

    /** 状态码：200成功 400参数/业务错误 401未登录 403权限不足 500服务器异常 */
    private Integer code;
    /** 提示信息 */
    private String message;
    /** 返回数据 */
    private T data;

    public static <T> Result<T> ok(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("操作成功");
        result.setData(data);
        return result;
    }

    public static <T> Result<T> ok() {
        return ok(null);
    }

    public static <T> Result<T> fail(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
}
