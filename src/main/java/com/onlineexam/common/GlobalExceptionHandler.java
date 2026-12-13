package com.onlineexam.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

 //全局异常处理器
 //任何接口（包括拦截器）抛出的异常都会被这里捕获，统一转成 {code, message, data} 格式返回
 //好处：Controller 里不用到处写 try-catch，异常处理集中管理

//快速生成日志对象
@Slf4j
@RestControllerAdvice                                //拦截所有控制器抛出的异常，并且返回 JSON。
public class GlobalExceptionHandler {

    //业务异常：账号不存在、密码错误、未登录(401)、权限不足(403)等主动抛出的异常
    @ExceptionHandler(BizException.class)
    public Result<Void> handleBizException(BizException e) {
        return Result.fail(e.getCode(), e.getMessage());            //错误码和提示文字打包返回给前端
    }

    //参数校验异常：@NotBlank，@Valid等校验注解不通过时抛出，取第一条错误提示返回
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidException(MethodArgumentNotValidException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String message = fieldError == null ? "参数错误" : fieldError.getDefaultMessage();
        return Result.fail(400, message);
    }

    //请求体解析异常：JSON 格式错误、字段类型不对等
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<Void> handleNotReadable(HttpMessageNotReadableException e) {
        return Result.fail(400, "请求参数格式错误");
    }

    //兜底异常：未预料到的错误返回 500，避免把异常堆栈暴露给调用方
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.fail(500, "服务器内部错误");
    }
}
