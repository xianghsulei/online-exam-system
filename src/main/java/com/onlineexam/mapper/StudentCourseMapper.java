package com.onlineexam.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlineexam.entity.Course;
import com.onlineexam.entity.StudentCourse;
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
}
