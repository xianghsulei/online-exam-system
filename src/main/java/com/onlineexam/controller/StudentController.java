package com.onlineexam.controller;

import com.onlineexam.common.Result;
import com.onlineexam.dto.UpdateStudentRequest;
import com.onlineexam.entity.User;
import com.onlineexam.service.StudentService;
import com.onlineexam.vo.StudentInfoVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 学生端接口
 * 完整地址前缀：/api/student/...
 *
 * 同 TeacherController：零鉴权代码，token/角色校验由 LoginInterceptor 统一完成
 */
@RestController
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private StudentService studentService;

    /** 学生个人信息（含所选课程） */
    @GetMapping("/info")
    public Result<StudentInfoVO> info(@RequestAttribute("currentUser") User currentUser) {
        return Result.ok(studentService.getInfo(currentUser.getId()));
    }

    /** 修改个人信息（学号不可改——请求 DTO 里没有这个字段） */
    @PutMapping("/info")
    public Result<Void> updateInfo(@RequestAttribute("currentUser") User currentUser,
                                   @Valid @RequestBody UpdateStudentRequest request) {
        studentService.updateInfo(currentUser.getId(), request);
        return Result.ok();
    }
}
