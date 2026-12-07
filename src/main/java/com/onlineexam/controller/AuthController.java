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

/**
 * 登录接口
 * 完整地址：POST /api/auth/login（/api 来自 context-path 配置）
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * 登录：@Valid 触发 LoginRequest 里的参数校验；@RequestBody 把 JSON 请求体转成对象
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.ok(userService.login(request));
    }
}
