package com.onlineexam.vo;

import com.onlineexam.entity.Course;
import lombok.Data;

import java.util.List;


 //教师个人信息视图对象（VO）
 //为什么不用 User 实体直接返回：返回什么、不返回什么由 VO 控制
 //没有 password
@Data
public class TeacherInfoVO {

    private Long id;
    private String username;
    private String name;
    private String gender;
    private String phone;
    private String college;
    //工号
    private String employeeNo;
    //课程
    private List<Course> courses;
}
