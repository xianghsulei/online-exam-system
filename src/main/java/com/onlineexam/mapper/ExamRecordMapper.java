package com.onlineexam.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlineexam.entity.ExamRecord;
import com.onlineexam.vo.ExamRecordVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 考试成绩表 Mapper
 * 继承 BaseMapper 自动获得单表增删改查能力
 */
public interface ExamRecordMapper extends BaseMapper<ExamRecord> {

    /**
     * 手写 SQL #3：全部成绩列表（三表 INNER JOIN）
     * exam_record 只存外键（student_id/course_id），展示要姓名和课程名，必须联表：
     *   - er/u/c 是表别名，JOIN 后表名太长，别名让 SQL 简洁
     *   - INNER JOIN：成绩记录必然有对应的学生和课程（外键完整），用内连接语义正确；
     *     LEFT JOIN 留给"允许没有匹配"的场景（Day 7 学生课程列表用到）
     *   - u.name AS student_name：别名转下划线命名，配合驼峰映射自动装进 VO 的 studentName
     *   - ORDER BY submit_time DESC：最新成绩排前面
     */
    @Select("SELECT er.id, er.student_id, er.course_id, er.score, er.total_score, er.submit_time, " +
            "u.name AS student_name, c.course_name " +
            "FROM exam_record er " +
            "INNER JOIN `user` u ON er.student_id = u.id " +
            "INNER JOIN course c ON er.course_id = c.id " +
            "ORDER BY er.submit_time DESC")
    List<ExamRecordVO> selectAllWithNames();

    /**
     * 手写 SQL #4：某学生某课程的全部考试记录（重考历史）
     * 双参数查询：@Param 给两个参数起名，SQL 里按名字引用
     * ORDER BY submit_time ASC：按考试先后展示每一次成绩
     */
    @Select("SELECT * FROM exam_record " +
            "WHERE student_id = #{studentId} AND course_id = #{courseId} " +
            "ORDER BY submit_time ASC")
    List<ExamRecord> selectByStudentAndCourse(@Param("studentId") Long studentId,
                                              @Param("courseId") Long courseId);

    /**
     * 手写 SQL #6：某学生某课程的考试次数（COUNT 聚合）
     * 用途：交卷的"重考门槛"——已考过（次数>0）且没点重考就拒绝
     * 为什么手写：这是真正的"数据库聚合需求"（只关心数量，不取行），
     * COUNT(*) 比查回全部行再在 Java 里数高效得多
     */
    @Select("SELECT COUNT(*) FROM exam_record " +
            "WHERE student_id = #{studentId} AND course_id = #{courseId}")
    Long selectAttemptCount(@Param("studentId") Long studentId,
                            @Param("courseId") Long courseId);
}
