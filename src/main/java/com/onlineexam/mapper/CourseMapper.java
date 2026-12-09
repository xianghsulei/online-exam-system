package com.onlineexam.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlineexam.entity.Course;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 课程表 Mapper
 * 继承 BaseMapper 自动获得单表增删改查能力
 */
public interface CourseMapper extends BaseMapper<Course> {

    /**
     * 手写 SQL #1：查询指定教师的课程列表
     * #{teacherId} 是占位符，MyBatis 会替换成实际参数值（预编译，防 SQL 注入）
     * ORDER BY id 保证列表顺序稳定
     */
    @Select("SELECT * FROM course WHERE teacher_id = #{teacherId} ORDER BY id")
    List<Course> selectByTeacherId(@Param("teacherId") Long teacherId);
}
