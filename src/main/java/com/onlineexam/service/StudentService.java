package com.onlineexam.service;

import com.onlineexam.dto.UpdateStudentRequest;
import com.onlineexam.vo.StudentInfoVO;

/**
 * 学生端服务接口：学生端所有业务逻辑都在这
 */
public interface StudentService {

    /** 学生个人信息（含所选课程） */
    StudentInfoVO getInfo(Long studentId);

    /** 修改个人信息（姓名/性别/手机号/学院可改，学号不可改） */
    void updateInfo(Long studentId, UpdateStudentRequest request);
}
