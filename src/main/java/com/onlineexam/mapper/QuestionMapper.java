package com.onlineexam.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlineexam.entity.Question;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface QuestionMapper extends BaseMapper<Question> {

     //查询指定课程的全部考题
    @Select("SELECT * FROM question WHERE course_id = #{courseId} ORDER BY id")
    List<Question> selectByCourseId(@Param("courseId") Long courseId);
}
