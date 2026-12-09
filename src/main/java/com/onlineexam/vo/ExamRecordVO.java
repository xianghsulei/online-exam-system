package com.onlineexam.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 成绩记录视图对象（三表 JOIN 的结果）
 * exam_record 表只存外键 id，展示需要姓名和课程名，所以联表后组装成这个 VO
 */
@Data
public class ExamRecordVO {

    /** 成绩记录ID */
    private Long id;
    /** 学生ID */
    private Long studentId;
    /** 课程ID */
    private Long courseId;
    /** 学生姓名（来自 user 表） */
    private String studentName;
    /** 课程名（来自 course 表） */
    private String courseName;
    /** 得分 */
    private Integer score;
    /** 满分 */
    private Integer totalScore;
    /** 交卷时间 */
    private LocalDateTime submitTime;
}
