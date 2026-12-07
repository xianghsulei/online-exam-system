package com.onlineexam.controller;

import com.onlineexam.common.Result;
import com.onlineexam.entity.User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 学生端接口
 * 完整地址前缀：/api/student/...
 *
 * 同 TeacherController：零鉴权代码，token/角色校验由 LoginInterceptor 统一完成
 */
@RestController
@RequestMapping("/student")
public class StudentController {

    /** 学生个人信息 */
    @GetMapping("/info")
    public Result<User> info(@RequestAttribute("currentUser") User currentUser) {
        return Result.ok(currentUser);
    }
}
