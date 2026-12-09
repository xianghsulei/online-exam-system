package com.onlineexam.vo;

import lombok.Data;

/**
 * 学生课程视图对象（LEFT JOIN + GROUP BY 聚合结果）
 * attemptCount = 0 表示未考过；> 0 表示已考过（"不能继续考试，除非重考"的依据）
 * bestScore 为空 = 未考过
 */
@Data
public class StudentCourseVO {

    private Long courseId;
    private String courseName;
    /** 考试次数（COUNT 聚合） */
    private Long attemptCount;
    /** 历史最高分（MAX 聚合；未考过为 null） */
    private Integer bestScore;
}
