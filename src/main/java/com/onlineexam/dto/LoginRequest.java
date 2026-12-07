package com.onlineexam.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 登录请求参数
 * @NotBlank：参数校验注解，为空时直接返回"xxx不能为空"，不进入业务逻辑
 */
@Data
public class LoginRequest {

    @NotBlank(message = "账号不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;
}
