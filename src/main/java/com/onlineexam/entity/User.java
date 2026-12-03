package com.onlineexam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体：教师和学生共表，role 区分
 */
@Data
@TableName("`user`")
public class User {

    /** 主键ID（自增） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录账号 */
    private String username;

    /** 登录密码（MD5 加密存储），返回 JSON 时忽略，防止泄露 */
    @JsonIgnore
    private String password;

    /** 角色：teacher-教师 / student-学生 */
    private String role;

    /** 姓名 */
    private String name;

    /** 性别 */
    private String gender;

    /** 手机号 */
    private String phone;

    /** 所在学院 */
    private String college;

    /** 工号（教师专用） */
    private String employeeNo;

    /** 学号（学生专用） */
    private String studentNo;

    /** 创建时间 */
    private LocalDateTime createTime;
}
