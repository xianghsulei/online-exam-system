package com.onlineexam.service;

import com.onlineexam.entity.Course;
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
}
