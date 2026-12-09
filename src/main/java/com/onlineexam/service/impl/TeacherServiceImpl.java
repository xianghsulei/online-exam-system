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

/**
 * 教师端服务实现
 * 鉴权由 LoginInterceptor 统一完成，这里只做业务规则校验
 */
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

    @Override
    public TeacherInfoVO getInfo(Long teacherId) {
        User user = userMapper.selectById(teacherId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        TeacherInfoVO vo = new TeacherInfoVO();
        BeanUtils.copyProperties(user, vo);
        vo.setCourses(courseMapper.selectByTeacherId(teacherId));
        return vo;
    }

    @Override
    public List<Course> listMyCourses(Long teacherId) {
        return courseMapper.selectByTeacherId(teacherId);
    }

    // ==================== 考题管理 ====================

    @Override
    public List<Question> listQuestions(Long teacherId, Long courseId) {
        getOwnCourse(teacherId, courseId);      // 越权校验：不是自己的课直接抛 403
        return questionMapper.selectByCourseId(courseId);   // 手写 SQL #2
    }

    @Override
    public void addQuestion(Long teacherId, QuestionRequest request) {
        getOwnCourse(teacherId, request.getCourseId());     // 只能往自己的课里加题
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
        // 按"题目当前所属课程"校验归属——请求里的 courseId 不参与更新（题目不能换课）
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
        // 成绩表存的是交卷时的分数快照，删题不影响历史成绩记录
        questionMapper.deleteById(questionId);
    }

    // ==================== 考试情况查询 ====================

    @Override
    public List<ExamRecordVO> listAllExamRecords() {
        // 需求：教师查看所有考生的成绩（姓名、科目、成绩、考试时间）——三表 JOIN 手写 SQL #3
        return examRecordMapper.selectAllWithNames();
    }

    @Override
    public List<ExamRecord> listStudentCourseRecords(Long studentId, Long courseId) {
        // 某学生某课程的全部记录：每次考试一条，重考多次就返回多次——手写 SQL #4
        return examRecordMapper.selectByStudentAndCourse(studentId, courseId);
    }

    // ==================== 私有助手方法 ====================

    /**
     * 越权校验：课程必须存在，且必须是当前教师教的
     * 4 个考题接口都先过这一关——"只能操作自己课程的题目"的业务规则只写一处
     */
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

    /**
     * 答案与分值业务校验
     */
    private void validateAnswer(QuestionRequest request) {
        String answer = request.getAnswer().trim().toUpperCase();   // 容错：小写 a 也接受，统一转大写
        if (!"A".equals(answer) && !"B".equals(answer) && !"C".equals(answer) && !"D".equals(answer)) {
            throw new BizException("正确答案只能是A/B/C/D");
        }
        if (request.getScore() == null || request.getScore() <= 0) {
            throw new BizException("分值必须大于0");
        }
        request.setAnswer(answer);      // 规范化后写回，保证入库的一定是大写
    }
}
