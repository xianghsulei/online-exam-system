package com.onlineexam.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlineexam.entity.Question;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 考题表 Mapper
 * 继承 BaseMapper 自动获得单表增删改查能力
 */
public interface QuestionMapper extends BaseMapper<Question> {

    /**
     * 手写 SQL #2：查询指定课程的全部考题
     * 教师端管理题目和学生端考试取题都用它，ORDER BY id 保证顺序稳定
     */
    @Select("SELECT * FROM question WHERE course_id = #{courseId} ORDER BY id")
    List<Question> selectByCourseId(@Param("courseId") Long courseId);
}
