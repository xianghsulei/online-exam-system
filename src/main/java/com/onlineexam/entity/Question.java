package com.onlineexam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 考题实体：单选题（A/B/C/D 四选一）
 */
@Data
@TableName("question")
public class Question {

    /** 主键ID（自增） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属课程ID */
    private Long courseId;

    /** 题干 */
    private String content;

    /** 选项A */
    private String optionA;

    /** 选项B */
    private String optionB;

    /** 选项C */
    private String optionC;

    /** 选项D */
    private String optionD;

    /**
     * 正确答案：A/B/C/D
     * 教师端接口返回实体（含答案，管理题目需要看答案）；
     * 学生端考试接口返回 QuestionVO（结构上不含答案字段）——答案隔离在输出层做，不在实体层锁
     */
    private String answer;

    /** 分值 */
    private Integer score;

    /** 创建时间 */
    private LocalDateTime createTime;
}
