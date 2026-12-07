package com.onlineexam.dto;

import lombok.Data;

/**
 * 登录成功返回：token 是后续所有请求的"通行证"，role 决定前端进教师端还是学生端
 */
@Data
public class LoginResponse {

    /** 登录凭证，后续请求放在请求头 Header 的 token 里 */
    private String token;

    /** 用户ID */
    private Long userId;

    /** 角色：teacher-教师 / student-学生 */
    private String role;

    /** 姓名 */
    private String name;
}
