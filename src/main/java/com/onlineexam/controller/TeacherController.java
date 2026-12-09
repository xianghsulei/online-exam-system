package com.onlineexam.controller;

import com.onlineexam.common.Result;
import com.onlineexam.dto.QuestionRequest;
import com.onlineexam.entity.Course;
import com.onlineexam.entity.ExamRecord;
import com.onlineexam.entity.Question;
import com.onlineexam.entity.User;
import com.onlineexam.service.TeacherService;
import com.onlineexam.vo.ExamRecordVO;
import com.onlineexam.vo.TeacherInfoVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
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

    /** 某门课的考题列表 */
    @GetMapping("/courses/{courseId}/questions")
    public Result<List<Question>> questions(@RequestAttribute("currentUser") User currentUser,
                                            @PathVariable Long courseId) {
        return Result.ok(teacherService.listQuestions(currentUser.getId(), courseId));
    }

    /** 新增考题 */
    @PostMapping("/questions")
    public Result<Void> addQuestion(@RequestAttribute("currentUser") User currentUser,
                                    @Valid @RequestBody QuestionRequest request) {
        teacherService.addQuestion(currentUser.getId(), request);
        return Result.ok();
    }

    /** 修改考题 */
    @PutMapping("/questions/{questionId}")
    public Result<Void> updateQuestion(@RequestAttribute("currentUser") User currentUser,
                                       @PathVariable Long questionId,
                                       @Valid @RequestBody QuestionRequest request) {
        teacherService.updateQuestion(currentUser.getId(), questionId, request);
        return Result.ok();
    }

    /** 删除考题 */
    @DeleteMapping("/questions/{questionId}")
    public Result<Void> deleteQuestion(@RequestAttribute("currentUser") User currentUser,
                                       @PathVariable Long questionId) {
        teacherService.deleteQuestion(currentUser.getId(), questionId);
        return Result.ok();
    }

    /** 全部考生的成绩列表（三表 JOIN：姓名、科目、成绩、考试时间） */
    @GetMapping("/exam-records")
    public Result<List<ExamRecordVO>> examRecords(@RequestAttribute("currentUser") User currentUser) {
        return Result.ok(teacherService.listAllExamRecords());
    }

    /** 某学生某课程的全部考试记录（重考多次展示每次成绩） */
    @GetMapping("/exam-records/student/{studentId}/course/{courseId}")
    public Result<List<ExamRecord>> studentCourseRecords(@RequestAttribute("currentUser") User currentUser,
                                                         @PathVariable Long studentId,
                                                         @PathVariable Long courseId) {
        return Result.ok(teacherService.listStudentCourseRecords(studentId, courseId));
    }
}
