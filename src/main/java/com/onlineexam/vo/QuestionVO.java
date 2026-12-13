package com.onlineexam.vo;

import lombok.Data;


 //学生考试视图对象
 //结构上没有 answer 和 courseId 字段
 //答案隔离在输出层
@Data
public class QuestionVO {

    private Long id;
    private String content;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    //分值（学生可见，知道每题多少分）
    private Integer score;
}
