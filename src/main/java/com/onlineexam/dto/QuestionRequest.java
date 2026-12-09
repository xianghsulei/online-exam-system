package com.onlineexam.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 考题新增/修改请求参数
 * 新增时需要 courseId（题目归属哪门课）；修改时 courseId 不参与更新（题目不能换课）
 */
@Data
public class QuestionRequest {

    /** 所属课程ID（新增时必填） */
    @NotNull(message = "课程ID不能为空")
    private Long courseId;

    /** 题干 */
    @NotBlank(message = "题干不能为空")
    private String content;

    @NotBlank(message = "选项A不能为空")
    private String optionA;

    @NotBlank(message = "选项B不能为空")
    private String optionB;

    @NotBlank(message = "选项C不能为空")
    private String optionC;

    @NotBlank(message = "选项D不能为空")
    private String optionD;

    /** 正确答案：A/B/C/D（业务层还会校验必须是这四个字母之一） */
    @NotBlank(message = "正确答案不能为空")
    private String answer;

    /** 分值 */
    @NotNull(message = "分值不能为空")
    private Integer score;
}
