package com.onlineexam.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 学生个人信息修改请求
 * 注意：没有 studentNo 字段 —— 学号是学籍身份标识，不允许修改，
 *       结构上不接收这个字段 = 从源头堵住，而不是在业务里"检查了但拦不住"
 */
@Data
public class UpdateStudentRequest {

    @NotBlank(message = "姓名不能为空")
    private String name;

    @NotBlank(message = "性别不能为空")
    private String gender;

    @NotBlank(message = "手机号不能为空")
    private String phone;

    @NotBlank(message = "学院不能为空")
    private String college;
}
