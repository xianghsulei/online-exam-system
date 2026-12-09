package com.onlineexam.vo;

import com.onlineexam.entity.Course;
import lombok.Data;

import java.util.List;

/**
 * 学生个人信息视图对象
 * 无 password 字段（结构性防泄露）；含所选课程列表
 */
@Data
public class StudentInfoVO {

    private Long id;
    private String username;
    private String name;
    private String gender;
    private String phone;
    private String college;
    /** 学号（只读展示，修改接口不接收这个字段 = 学号不可改） */
    private String studentNo;
    /** 所选课程 */
    private List<Course> courses;
}
