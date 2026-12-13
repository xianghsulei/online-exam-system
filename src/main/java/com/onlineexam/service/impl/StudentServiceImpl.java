package com.onlineexam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlineexam.common.BizException;
import com.onlineexam.dto.SubmitExamRequest;
import com.onlineexam.dto.UpdateStudentRequest;
import com.onlineexam.entity.ExamRecord;
import com.onlineexam.entity.Question;
import com.onlineexam.entity.StudentCourse;
import com.onlineexam.entity.User;
import com.onlineexam.mapper.ExamRecordMapper;
import com.onlineexam.mapper.QuestionMapper;
import com.onlineexam.mapper.StudentCourseMapper;
import com.onlineexam.mapper.UserMapper;
import com.onlineexam.service.StudentService;
import com.onlineexam.vo.QuestionVO;
import com.onlineexam.vo.StudentCourseVO;
import com.onlineexam.vo.StudentInfoVO;
import com.onlineexam.vo.SubmitExamResponse;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

 //学生端服务实现
 //鉴权由 LoginInterceptor 统一完成，这里只做业务规则
@Service
public class StudentServiceImpl implements StudentService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private StudentCourseMapper studentCourseMapper;

    @Autowired
    private QuestionMapper questionMapper;

    @Autowired
    private ExamRecordMapper examRecordMapper;

    //获取学生个人信息
    @Override
    public StudentInfoVO getInfo(Long studentId) {
        User user = userMapper.selectById(studentId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        StudentInfoVO vo = new StudentInfoVO();
        BeanUtils.copyProperties(user, vo);                     // 把用户信息复制到 StudentInfoVO，VO 无 password 字段，不会拷过去
        //调用手写两表关联 SQL，查出这个学生选了哪些课程，放进 VO 返回。
        vo.setCourses(studentCourseMapper.selectCoursesByStudentId(studentId));
        return vo;
    }

    //修改学生信息
    @Override
    public void updateInfo(Long studentId, UpdateStudentRequest request) {
        User exists = userMapper.selectById(studentId);
        if (exists == null) {
            throw new BizException("用户不存在");
        }

        //只放允许修改的 4 个字段
        // updateById 只更新非空字段
        User update = new User();
        update.setId(studentId);
        update.setName(request.getName());
        update.setGender(request.getGender());
        update.setPhone(request.getPhone());
        update.setCollege(request.getCollege());
        userMapper.updateById(update);
    }




    // ==================== 考试 ====================

     //查看我的课程
    @Override
    public List<StudentCourseVO> listMyCourses(Long studentId) {
        // 手写 SQL   LEFT JOIN + GROUP BY + COUNT/MAX 聚合
        return studentCourseMapper.selectWithExamStatus(studentId);
    }

    //开始考试
    @Override
    public List<QuestionVO> startExam(Long studentId, Long courseId) {
        //只能考自己选的课
        Long count = studentCourseMapper.selectCount(
                new LambdaQueryWrapper<StudentCourse>()                  //写查询条件
                        .eq(StudentCourse::getStudentId, studentId)      //学生编号 = 当前这个学生。
                        .eq(StudentCourse::getCourseId, courseId));      //课程编号 = 要考的这门课。
        if (count == 0) {
            throw new BizException(403, "未选修该课程，无法参加考试");
        }

        //查题（复用教师端的手写 SQL）
        List<Question> questions = questionMapper.selectByCourseId(courseId);

        //转成 QuestionVO，去掉答案返回前端
        //copyProperties 只拷同名属性
        List<QuestionVO> result = new ArrayList<>();
        for (Question q : questions) {             //一条一条
            QuestionVO vo = new QuestionVO();
            BeanUtils.copyProperties(q, vo);
            result.add(vo);
        }
        return result;
    }

    //提交试卷
    @Override
    public SubmitExamResponse submitExam(Long studentId, Long courseId, SubmitExamRequest request) {
        //只能考自己选的课
        Long scCount = studentCourseMapper.selectCount(
                new LambdaQueryWrapper<StudentCourse>()
                        .eq(StudentCourse::getStudentId, studentId)
                        .eq(StudentCourse::getCourseId, courseId));
        if (scCount == 0) {
            throw new BizException(403, "未选修该课程，无法参加考试");
        }

        //重考门槛：已考过（次数>0）且没点重考 → 拒绝   （手写 SQL：COUNT 聚合）
        Long attemptCount = examRecordMapper.selectAttemptCount(studentId, courseId);
        if (attemptCount > 0 && !Boolean.TRUE.equals(request.getRetake())) {
            throw new BizException("已参加过该课程考试，请点击重考");
        }

        //查题（含答案，服务端批改用）
        List<Question> questions = questionMapper.selectByCourseId(courseId);
        if (questions.isEmpty()) {
            throw new BizException("该课程暂无考题");
        }

        //答案条数必须等于题目数（缺题/多题都拒绝）
        if (request.getAnswers().size() != questions.size()) {
            throw new BizException("答案数量与题目数量不一致，请全部作答");
        }

        //算出总分
        int totalScore = 0;
        Map<Long, Question> questionMap = new HashMap<>();
        for (Question q : questions) {
            totalScore += q.getScore();
            questionMap.put(q.getId(), q);               //做成 Map，后面批改的时候，根据学生提交的题目 id 快速拿到原题和答案，不用再循环一遍列表去找，速度更快。
        }

        // ⑥ 逐题批改，同时防重复提交同一题
        int score = 0;
        int correct = 0;
        Set<Long> seenIds = new HashSet<>();          // seenIds是集合，记下已批改过的题目id，防同一题提交两次    hashset特点是不能发放重复数据
        for (SubmitExamRequest.AnswerItem item : request.getAnswers()) {
            Question q = questionMap.get(item.getQuestionId());
            if (q == null) {
                throw new BizException("答案中包含不存在的题目");
            }
            if (!seenIds.add(item.getQuestionId())) {
                throw new BizException("存在重复的题目答案");       //放不进去就抛异常
            }
            //字符串比对
            if (item.getAnswer().trim().toUpperCase().equals(q.getAnswer())) {         //.trim()去掉答案前后多余的空格
                score += q.getScore();
                correct++;
            }
        }

        //保存成绩
        ExamRecord record = new ExamRecord();
        record.setStudentId(studentId);
        record.setCourseId(courseId);
        record.setScore(score);
        record.setTotalScore(totalScore);
        examRecordMapper.insert(record);

        //组装返回前端
        SubmitExamResponse response = new SubmitExamResponse();
        response.setScore(score);
        response.setTotalScore(totalScore);
        response.setCorrectCount(correct);
        response.setWrongCount(questions.size() - correct);
        return response;
    }
}
