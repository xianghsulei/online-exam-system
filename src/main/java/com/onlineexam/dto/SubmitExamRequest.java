package com.onlineexam.dto;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 交卷请求参数
 */
@Data
public class SubmitExamRequest {

    /** 作答列表：{questionId, answer}。@NotEmpty 列表不能为空；@Valid 触发嵌套校验 */
    @NotEmpty(message = "答案列表不能为空")
    @Valid
    private List<AnswerItem> answers;

    /** 是否重考：已考过的课程必须 retake=true 才能再次交卷（false 或 null 都按普通交卷处理） */
    private Boolean retake;

    /**
     * 单个作答
     */
    @Data
    public static class AnswerItem {

        @NotNull(message = "题目ID不能为空")
        private Long questionId;

        @NotBlank(message = "答案不能为空")
        private String answer;
    }
}
