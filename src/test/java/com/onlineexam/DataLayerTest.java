package com.onlineexam;

import com.onlineexam.mapper.CourseMapper;
import com.onlineexam.mapper.ExamRecordMapper;
import com.onlineexam.mapper.QuestionMapper;
import com.onlineexam.mapper.StudentCourseMapper;
import com.onlineexam.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 数据层连通性验证：实体类 + Mapper + 数据库三者打通检查
 * 期望结果：用户3、课程2、选课4、考题20、成绩4
 */
@SpringBootTest
class DataLayerTest {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private StudentCourseMapper studentCourseMapper;

    @Autowired
    private QuestionMapper questionMapper;

    @Autowired
    private ExamRecordMapper examRecordMapper;

    @Test
    void dataLayerCheck() {
        System.out.println("========== 数据层连通性验证 ==========");
        System.out.println("用户表数量: " + userMapper.selectCount(null) + "（期望 3）");
        System.out.println("课程表数量: " + courseMapper.selectCount(null) + "（期望 2）");
        System.out.println("选课表数量: " + studentCourseMapper.selectCount(null) + "（期望 4）");
        System.out.println("考题表数量: " + questionMapper.selectCount(null) + "（期望 20）");
        System.out.println("成绩表数量: " + examRecordMapper.selectCount(null) + "（期望 4）");
        System.out.println("======================================");
    }
}
