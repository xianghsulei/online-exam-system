package com.onlineexam.service;

import com.onlineexam.dto.QuestionRequest;
import com.onlineexam.entity.Course;
import com.onlineexam.entity.ExamRecord;
import com.onlineexam.entity.Question;
import com.onlineexam.vo.ExamRecordVO;
import com.onlineexam.vo.TeacherInfoVO;

import java.util.List;

/**
 * 教师端服务接口：教师端所有业务逻辑都在这
 */
public interface TeacherService {

    /** 教师个人信息（含教授的课程列表） */
    TeacherInfoVO getInfo(Long teacherId);

    /** 我教的课程列表 */
    List<Course> listMyCourses(Long teacherId);

    /** 某门课的考题列表（只能看自己课的题） */
    List<Question> listQuestions(Long teacherId, Long courseId);

    /** 新增考题（只能往自己课里加） */
    void addQuestion(Long teacherId, QuestionRequest request);

    /** 修改考题（只能改自己课的题，题目不能换课） */
    void updateQuestion(Long teacherId, Long questionId, QuestionRequest request);

    /** 删除考题（只能删自己课的题） */
    void deleteQuestion(Long teacherId, Long questionId);

    /** 全部考生的成绩列表（三表 JOIN，含姓名和课程名） */
    List<ExamRecordVO> listAllExamRecords();

    /** 某学生某课程的全部考试记录（重考历史，按时间先后） */
    List<ExamRecord> listStudentCourseRecords(Long studentId, Long courseId);
}
