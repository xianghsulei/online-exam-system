package com.onlineexam.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlineexam.entity.Course;
import com.onlineexam.entity.StudentCourse;
import com.onlineexam.vo.StudentCourseVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 学生选课表 Mapper
 * 继承 BaseMapper 自动获得单表增删改查能力
 */
public interface StudentCourseMapper extends BaseMapper<StudentCourse> {

    /**
     * 手写 SQL：学生选的课程列表（两表 INNER JOIN）
     * student_course 表只有"学生id-课程id"的对应关系，没有课程名，
     * 联 course 表拿到完整课程信息；c.* 表示只取 course 表的列
     */
    @Select("SELECT c.* FROM student_course sc " +
            "INNER JOIN course c ON sc.course_id = c.id " +
            "WHERE sc.student_id = #{studentId} " +
            "ORDER BY c.id")
    List<Course> selectCoursesByStudentId(@Param("studentId") Long studentId);

    /**
     * 手写 SQL #5：学生课程列表（含考试状态）——LEFT JOIN + GROUP BY + 聚合
     *
     * INNER JOIN course：拿到课程名（选课记录一定对应真实课程）
     * LEFT JOIN exam_record：拿到考试成绩。为什么 LEFT 不用 INNER——
     *      没考过的课程没有成绩记录，INNER JOIN 会把没考过的课整行丢掉，
     *      LEFT JOIN 保留课程行、成绩列为 NULL（COUNT 得 0、MAX 得 null = 未考）
     *      这正是"考试状态"要表达的："没考过的课也要显示"
     * JOIN 条件里两个 AND 同时限定课程和学生：只统计"这个学生在这门课"的成绩
     * GROUP BY c.id, c.course_name：聚合前先按课程分组——
     *      COUNT(er.id) 每组数几条成绩 = 考试次数；MAX(er.score) 每组最高分
     *      （MySQL 的 ONLY_FULL_GROUP_BY 要求 SELECT 的非聚合列都要在 GROUP BY 里）
     * 别名 course_id/course_name/attempt_count/best_score 配合驼峰映射自动装进 VO
     */
    @Select("SELECT c.id AS course_id, c.course_name, " +
            "COUNT(er.id) AS attempt_count, " +
            "MAX(er.score) AS best_score " +
            "FROM student_course sc " +
            "INNER JOIN course c ON sc.course_id = c.id " +
            "LEFT JOIN exam_record er ON er.course_id = sc.course_id AND er.student_id = sc.student_id " +
            "WHERE sc.student_id = #{studentId} " +
            "GROUP BY c.id, c.course_name " +
            "ORDER BY c.id")
    List<StudentCourseVO> selectWithExamStatus(@Param("studentId") Long studentId);
}
