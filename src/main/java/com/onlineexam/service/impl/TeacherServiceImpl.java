package com.onlineexam.service.impl;

import com.onlineexam.common.BizException;
import com.onlineexam.dto.QuestionRequest;
import com.onlineexam.entity.Course;
import com.onlineexam.entity.ExamRecord;
import com.onlineexam.entity.Question;
import com.onlineexam.entity.User;
import com.onlineexam.mapper.CourseMapper;
import com.onlineexam.mapper.ExamRecordMapper;
import com.onlineexam.mapper.QuestionMapper;
import com.onlineexam.mapper.UserMapper;
import com.onlineexam.service.TeacherService;
import com.onlineexam.vo.ExamRecordVO;
import com.onlineexam.vo.TeacherInfoVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

 //教师端服务实现
 //鉴权由 LoginInterceptor 统一完成，这里只做业务规则校验
@Service
public class TeacherServiceImpl implements TeacherService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private QuestionMapper questionMapper;

    @Autowired
    private ExamRecordMapper examRecordMapper;

    // ==================== 个人信息 ====================
    //重写
    @Override
    public TeacherInfoVO getInfo(Long teacherId) {
        User user = userMapper.selectById(teacherId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        TeacherInfoVO vo = new TeacherInfoVO();
        BeanUtils.copyProperties(user, vo);         //Spring 提供的工具。如果 user 和 vo 里面属性名字一样，就自动把值复制过去，不用手动写一堆 setName、setUsername。
        vo.setCourses(courseMapper.selectByTeacherId(teacherId));
        return vo;
    }

    @Override
    public List<Course> listMyCourses(Long teacherId) {
        return courseMapper.selectByTeacherId(teacherId);     //调用Mapper查所有课
    }



    // ==================== 考题管理 ====================

    @Override
    public List<Question> listQuestions(Long teacherId, Long courseId) {
        getOwnCourse(teacherId, courseId);      // 越权校验：不是自己的课直接抛 403
        return questionMapper.selectByCourseId(courseId);   //题目
    }

    @Override
    public void addQuestion(Long teacherId, QuestionRequest request) {
        getOwnCourse(teacherId, request.getCourseId());     // 校验，自己的课才能加题
        validateAnswer(request);                            // 答案格式、分值校验

        Question question = new Question();
        BeanUtils.copyProperties(request, question);        // 同名属性自动拷贝（courseId/content/选项/答案/分值）
        questionMapper.insert(question);                    // BaseMapper 单表插入
    }

    @Override
    public void updateQuestion(Long teacherId, Long questionId, QuestionRequest request) {
        Question question = questionMapper.selectById(questionId);
        if (question == null) {
            throw new BizException("题目不存在");
        }
        //courseId 不参与更新（题目不能换课）
        getOwnCourse(teacherId, question.getCourseId());
        validateAnswer(request);

        // updateById 只更新非空字段：这里只放要改的字段，courseId/createTime 不会被覆盖
        Question update = new Question();
        update.setId(questionId);
        update.setContent(request.getContent());
        update.setOptionA(request.getOptionA());
        update.setOptionB(request.getOptionB());
        update.setOptionC(request.getOptionC());
        update.setOptionD(request.getOptionD());
        update.setAnswer(request.getAnswer());
        update.setScore(request.getScore());
        questionMapper.updateById(update);
    }

    @Override
    public void deleteQuestion(Long teacherId, Long questionId) {
        Question question = questionMapper.selectById(questionId);
        if (question == null) {
            throw new BizException("题目不存在");
        }
        getOwnCourse(teacherId, question.getCourseId());
        //删题不影响历史成绩记录
        questionMapper.deleteById(questionId);
    }



    // ==================== 考试情况查询 ====================

    @Override
    public List<ExamRecordVO> listAllExamRecords() {
        //调用手写多表关联SQL
        return examRecordMapper.selectAllWithNames();
    }

    @Override
    public List<ExamRecord> listStudentCourseRecords(Long studentId, Long courseId) {
        // 某学生某课程的全部记录-手写 SQL
        return examRecordMapper.selectByStudentAndCourse(studentId, courseId);
    }

    // ==================== 私有辅助方法 ====================

     //越权校验

     //只能操作自己课程的题目
    private Course getOwnCourse(Long teacherId, Long courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new BizException("课程不存在");
        }
        if (!teacherId.equals(course.getTeacherId())) {
            throw new BizException(403, "只能操作自己课程的题目");
        }
        return course;
    }

    //规范
    private void validateAnswer(QuestionRequest request) {
        String answer = request.getAnswer().trim().toUpperCase();   //统一转大写
        if (!"A".equals(answer) && !"B".equals(answer) && !"C".equals(answer) && !"D".equals(answer)) {
            throw new BizException("正确答案只能是A/B/C/D");
        }
        if (request.getScore() == null || request.getScore() <= 0) {
            throw new BizException("分值必须大于0");
        }
        request.setAnswer(answer);      // 规范化后写回，保证入库的一定是大写
    }
}
