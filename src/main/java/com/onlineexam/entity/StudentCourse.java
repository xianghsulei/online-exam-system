package com.onlineexam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 学生选课实体：学生-课程 多对多关系
 */
@Data
@TableName("student_course")
public class StudentCourse {

    /** 主键ID（自增） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 学生ID（user表） */
    private Long studentId;

    /** 课程ID（course表） */
    private Long courseId;
}
