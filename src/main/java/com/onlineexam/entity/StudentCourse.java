package com.onlineexam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


 //学生-课程 多对多关系是用中间表来实现的
@Data
@TableName("student_course")
public class StudentCourse {

    //主键ID
    @TableId(type = IdType.AUTO)
    private Long id;

    //学生ID
    private Long studentId;

    //课程ID
    private Long courseId;
}
