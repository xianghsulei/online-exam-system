package com.onlineexam.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlineexam.entity.Course;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

 // 继承 BaseMapper 自动获得单表增删改查能力
public interface CourseMapper extends BaseMapper<Course> {

    //查询指定教师的课程列表
    @Select("SELECT * FROM course WHERE teacher_id = #{teacherId} ORDER BY id")
    List<Course> selectByTeacherId(@Param("teacherId") Long teacherId);
}
