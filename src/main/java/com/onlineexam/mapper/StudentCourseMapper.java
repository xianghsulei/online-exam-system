package com.onlineexam.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlineexam.entity.Course;
import com.onlineexam.entity.StudentCourse;
import com.onlineexam.vo.StudentCourseVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;


public interface StudentCourseMapper extends BaseMapper<StudentCourse> {

     //学生选的课程列表
     //c.* 表示只取 course 表的列
    @Select("SELECT c.* FROM student_course sc " +
            "INNER JOIN course c ON sc.course_id = c.id " +
            "WHERE sc.student_id = #{studentId} " +
            "ORDER BY c.id")
    List<Course> selectCoursesByStudentId(@Param("studentId") Long studentId);

     //学生课程列表（含考试次数和最高分）
     //LEFT JOIN 保留课程行、成绩列为 NULL
     //聚合前先按课程分组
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
