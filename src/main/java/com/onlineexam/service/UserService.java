package com.onlineexam.service;

import com.onlineexam.dto.LoginRequest;
import com.onlineexam.dto.LoginResponse;

/**
 * 用户服务接口
 */
public interface UserService {

    /** 登录：校验账号密码，成功返回 token + 角色信息 */
    LoginResponse login(LoginRequest request);
}
