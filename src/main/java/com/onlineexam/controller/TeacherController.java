package com.onlineexam.controller;

import com.onlineexam.common.Result;
import com.onlineexam.entity.User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 教师端接口
 * 完整地址前缀：/api/teacher/...
 *
 * 注意：这里没有任何鉴权代码 —— token 校验和角色校验全部由 LoginInterceptor 统一完成。
 * @RequestAttribute("currentUser")：直接取出拦截器放进 request 的当前用户，
 *       不用再查库、不用再验权限，这就是"鉴权逻辑统一收口"的效果
 */
@RestController
@RequestMapping("/teacher")
public class TeacherController {

    /** 教师个人信息 */
    @GetMapping("/info")
    public Result<User> info(@RequestAttribute("currentUser") User currentUser) {
        // password 字段上有 @JsonIgnore，返回的 JSON 里自动没有密码
        return Result.ok(currentUser);
    }
}
