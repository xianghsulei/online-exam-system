package com.onlineexam.controller;

import com.onlineexam.common.Result;
import com.onlineexam.dto.SubmitExamRequest;
import com.onlineexam.dto.UpdateStudentRequest;
import com.onlineexam.entity.User;
import com.onlineexam.service.StudentService;
import com.onlineexam.vo.QuestionVO;
import com.onlineexam.vo.StudentCourseVO;
import com.onlineexam.vo.StudentInfoVO;
import com.onlineexam.vo.SubmitExamResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

 //学生端接口
 //完整地址前缀：/api/student/

//接口类，返回 JSON 给前端
@RestController
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private StudentService studentService;

    //学生个人信息（含所选课程）
    @GetMapping("/info")
    public Result<StudentInfoVO> info(@RequestAttribute("currentUser") User currentUser) {
        return Result.ok(studentService.getInfo(currentUser.getId()));
    }

    //修改个人信息（学号不可改——请求 DTO 里没有这个字段）
    @PutMapping("/info")
    public Result<Void> updateInfo(@RequestAttribute("currentUser") User currentUser,
                                   @Valid @RequestBody UpdateStudentRequest request) {                           //@RequestBody：前端 JSON 转为 QuestionRequest对象，@Valid：自动校验参数
        studentService.updateInfo(currentUser.getId(), request);
        return Result.ok();
    }

    //我的课程列表（含考试状态：次数/最高分）
    @GetMapping("/courses")
    public Result<List<StudentCourseVO>> courses(@RequestAttribute("currentUser") User currentUser) {
        return Result.ok(studentService.listMyCourses(currentUser.getId()));
    }

    //开始考试：返回考题（不含答案）
    @GetMapping("/courses/{courseId}/exam")
    public Result<List<QuestionVO>> exam(@RequestAttribute("currentUser") User currentUser,
                                         @PathVariable Long courseId) {
        return Result.ok(studentService.startExam(currentUser.getId(), courseId));
    }

    //交卷：服务端批改、保存成绩、返回分数
    @PostMapping("/courses/{courseId}/submit")
    public Result<SubmitExamResponse> submit(@RequestAttribute("currentUser") User currentUser,
                                             @PathVariable Long courseId,
                                             @Valid @RequestBody SubmitExamRequest request) {
        return Result.ok(studentService.submitExam(currentUser.getId(), courseId, request));
    }
}
