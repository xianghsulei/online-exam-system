package com.onlineexam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程实体：每门课归属一位教师
 */
@Data
@TableName("course")
public class Course {

    /** 主键ID（自增） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 课程名 */
    private String courseName;

    /** 授课教师ID（user表） */
    private Long teacherId;

    /** 创建时间 */
    private LocalDateTime createTime;
}
