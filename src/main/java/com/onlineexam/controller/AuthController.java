package com.onlineexam.controller;

import com.onlineexam.common.Result;
import com.onlineexam.dto.LoginRequest;
import com.onlineexam.dto.LoginResponse;
import com.onlineexam.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

 //登录接口
 //完整地址：POST /api/auth/login

//告诉 Spring 这是接口控制器，返回的数据直接发给前端（返回 JSON）
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;           //登录交给userService处理

    //登录：@Valid 触发 LoginRequest 里的参数校验；@RequestBody 把 JSON 请求体转成对象
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {     //Result<LoginResponse>统一包装返回结果     @Valid：自动校验前端传过来的参数，比如账号密码不能为空，不满足直接报错。
        return Result.ok(userService.login(request));                                  //@RequestBody：前端发过来的是 JSON 数据，自动转成 LoginRequest 对象（账号、密码就在这里面）。
    }
}
