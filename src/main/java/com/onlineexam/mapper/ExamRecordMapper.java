package com.onlineexam.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlineexam.entity.ExamRecord;
import com.onlineexam.vo.ExamRecordVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;


 // 继承 BaseMapper 自动获得单表增删改查能力
public interface ExamRecordMapper extends BaseMapper<ExamRecord> {

     //全部成绩列表
     // er/u/c 是表别名
    @Select("SELECT er.id, er.student_id, er.course_id, er.score, er.total_score, er.submit_time, " +
            "u.name AS student_name, c.course_name " +
            "FROM exam_record er " +
            "INNER JOIN `user` u ON er.student_id = u.id " +
            "INNER JOIN course c ON er.course_id = c.id " +
            "ORDER BY er.submit_time DESC")              //ORDER BY submit_time DESC：最新成绩排前面
    List<ExamRecordVO> selectAllWithNames();             //VO是专门用来装多张表拼出来的数据的


     //某学生某课程的全部考试记录（重考历史）
     //多条件查询查询：@Param 给两个参数起名，SQL 里按名字引用
     // ORDER BY submit_time ASC：按考试先后展示每一次成绩
    @Select("SELECT * FROM exam_record " +
            "WHERE student_id = #{studentId} AND course_id = #{courseId} " +
            "ORDER BY submit_time ASC")
    List<ExamRecord> selectByStudentAndCourse(@Param("studentId") Long studentId,
                                              @Param("courseId") Long courseId);


     //某学生某课程的考试次数
     //COUNT(*) 比查回全部行再在 Java 里数高效
    @Select("SELECT COUNT(*) FROM exam_record " +
            "WHERE student_id = #{studentId} AND course_id = #{courseId}")
    Long selectAttemptCount(@Param("studentId") Long studentId,
                            @Param("courseId") Long courseId);
}
