package com.onlineexam.service;

import com.onlineexam.dto.LoginRequest;
import com.onlineexam.dto.LoginResponse;

 //用户服务接口
public interface UserService {

    //登录
    LoginResponse login(LoginRequest request);
}
