package com.onlineexam.service;

import com.onlineexam.dto.SubmitExamRequest;
import com.onlineexam.dto.UpdateStudentRequest;
import com.onlineexam.vo.QuestionVO;
import com.onlineexam.vo.StudentCourseVO;
import com.onlineexam.vo.StudentInfoVO;
import com.onlineexam.vo.SubmitExamResponse;

import java.util.List;

/**
 * 学生端服务接口：学生端所有业务逻辑都在这
 */
public interface StudentService {

    /** 学生个人信息（含所选课程） */
    StudentInfoVO getInfo(Long studentId);

    /** 修改个人信息（姓名/性别/手机号/学院可改，学号不可改） */
    void updateInfo(Long studentId, UpdateStudentRequest request);

    /** 我的课程列表（含考试状态：次数/最高分） */
    List<StudentCourseVO> listMyCourses(Long studentId);

    /** 开始考试：返回考题（不含答案），只能考自己选的课 */
    List<QuestionVO> startExam(Long studentId, Long courseId);

    /** 交卷：服务端批改、保存成绩、返回分数；已考过需 retake=true 才能重考 */
    SubmitExamResponse submitExam(Long studentId, Long courseId, SubmitExamRequest request);
}
