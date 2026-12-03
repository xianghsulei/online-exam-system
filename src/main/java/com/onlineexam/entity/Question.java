package com.onlineexam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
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

    /** 正确答案：A/B/C/D，返回 JSON 时忽略，防止学生端拿到答案 */
    @JsonIgnore
    private String answer;

    /** 分值 */
    private Integer score;

    /** 创建时间 */
    private LocalDateTime createTime;
}
