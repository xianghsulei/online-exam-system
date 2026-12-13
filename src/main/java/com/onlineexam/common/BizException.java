package com.onlineexam.common;

import lombok.Getter;

//业务异常：业务规则不满足时抛出（如账号不存在、密码错误、未登录、权限不足），由全局异常处理器统一捕获，转成 JSON 返回给调用方

@Getter
public class BizException extends RuntimeException {

    //异常状态码，与 Result 的 code 对应
    private final Integer code;

    public BizException(Integer code, String message) {
        super(message);                                      //把提示信息交给父类
        this.code = code;
    }

    //默认按业务错误 400 处理
    public BizException(String message) {
        this(400, message);
    }
}
