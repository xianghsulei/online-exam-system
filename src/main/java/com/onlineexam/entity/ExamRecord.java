package com.onlineexam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

 //考试成绩实体：每次考试插入一条新记录

@Data
@TableName("exam_record")
public class ExamRecord {

    //主键ID
    @TableId(type = IdType.AUTO)
    private Long id;

    //学生ID
    private Long studentId;

    //课程ID
    private Long courseId;

    //得分
    private Integer score;

    //满分
    private Integer totalScore;

    //交卷时间
    private LocalDateTime submitTime;
}
