package com.onlineexam.vo;

import com.onlineexam.entity.Course;
import lombok.Data;

import java.util.List;

/**
 * 教师个人信息视图对象（VO）
 * 为什么不用 User 实体直接返回：返回什么、不返回什么由 VO 控制——
 * 这里没有 password 字段，从结构上保证密码永远不会出现在这个接口的 JSON 里
 */
@Data
public class TeacherInfoVO {

    private Long id;
    private String username;
    private String name;
    private String gender;
    private String phone;
    private String college;
    /** 工号 */
    private String employeeNo;
    /** 教授的课程 */
    private List<Course> courses;
}
