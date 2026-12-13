package com.onlineexam.vo;

import lombok.Data;

import java.time.LocalDateTime;

//成绩记录视图对象
@Data
public class ExamRecordVO {

    //成绩记录ID
    private Long id;
    //学生ID
    private Long studentId;
    //课程ID
    private Long courseId;
    //学生姓名
    private String studentName;
    //课程名
    private String courseName;
    //得分
    private Integer score;
    //满分
    private Integer totalScore;
    //交卷时间
    private LocalDateTime submitTime;
}
