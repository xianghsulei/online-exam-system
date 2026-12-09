package com.onlineexam.controller;

import com.onlineexam.common.Result;
import com.onlineexam.entity.Course;
import com.onlineexam.entity.User;
import com.onlineexam.service.TeacherService;
import com.onlineexam.vo.TeacherInfoVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 教师端接口
 * 完整地址前缀：/api/teacher/...
 *
 * 注意：这里没有任何鉴权代码 —— token 校验和角色校验全部由 LoginInterceptor 统一完成。
 * @RequestAttribute("currentUser")：直接取出拦截器放进 request 的当前用户
 */
@RestController
@RequestMapping("/teacher")
public class TeacherController {

    @Autowired
    private TeacherService teacherService;

    /** 教师个人信息（含教授的课程列表） */
    @GetMapping("/info")
    public Result<TeacherInfoVO> info(@RequestAttribute("currentUser") User currentUser) {
        return Result.ok(teacherService.getInfo(currentUser.getId()));
    }

    /** 我教的课程列表 */
    @GetMapping("/courses")
    public Result<List<Course>> courses(@RequestAttribute("currentUser") User currentUser) {
        return Result.ok(teacherService.listMyCourses(currentUser.getId()));
    }
}
