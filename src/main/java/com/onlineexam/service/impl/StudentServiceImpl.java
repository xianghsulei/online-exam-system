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

/**
 * 学生端服务实现
 * 鉴权由 LoginInterceptor 统一完成，这里只做业务规则
 */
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

    @Override
    public StudentInfoVO getInfo(Long studentId) {
        User user = userMapper.selectById(studentId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        StudentInfoVO vo = new StudentInfoVO();
        BeanUtils.copyProperties(user, vo);                     // VO 无 password 字段，不会拷过去
        // 所选课程：两表 JOIN 手写 SQL（student_course + course）
        vo.setCourses(studentCourseMapper.selectCoursesByStudentId(studentId));
        return vo;
    }

    @Override
    public void updateInfo(Long studentId, UpdateStudentRequest request) {
        User exists = userMapper.selectById(studentId);
        if (exists == null) {
            throw new BizException("用户不存在");
        }

        // 部分更新对象：只放允许修改的 4 个字段
        // updateById 只更新非空字段——studentNo/username/role 不在请求里，结构上就改不了
        User update = new User();
        update.setId(studentId);
        update.setName(request.getName());
        update.setGender(request.getGender());
        update.setPhone(request.getPhone());
        update.setCollege(request.getCollege());
        userMapper.updateById(update);
    }

    // ==================== 考试 ====================

    @Override
    public List<StudentCourseVO> listMyCourses(Long studentId) {
        // 手写 SQL #5：LEFT JOIN + GROUP BY + COUNT/MAX 聚合，一次查出每门课的考试状态
        return studentCourseMapper.selectWithExamStatus(studentId);
    }

    @Override
    public List<QuestionVO> startExam(Long studentId, Long courseId) {
        // ① 只能考自己选的课：选课表里查不到"我-这门课"的记录就拒绝
        Long count = studentCourseMapper.selectCount(
                new LambdaQueryWrapper<StudentCourse>()
                        .eq(StudentCourse::getStudentId, studentId)
                        .eq(StudentCourse::getCourseId, courseId));
        if (count == 0) {
            throw new BizException(403, "未选修该课程，无法参加考试");
        }

        // ② 查题（复用教师端的手写 SQL #2）
        List<Question> questions = questionMapper.selectByCourseId(courseId);

        // ③ 逐个转成 QuestionVO：结构上没有 answer/courseId 字段，
        //    copyProperties 只拷同名属性——答案在源头就进不了返回结构
        List<QuestionVO> result = new ArrayList<>();
        for (Question q : questions) {
            QuestionVO vo = new QuestionVO();
            BeanUtils.copyProperties(q, vo);
            result.add(vo);
        }
        return result;
    }

    @Override
    public SubmitExamResponse submitExam(Long studentId, Long courseId, SubmitExamRequest request) {
        // ① 只能考自己选的课
        Long scCount = studentCourseMapper.selectCount(
                new LambdaQueryWrapper<StudentCourse>()
                        .eq(StudentCourse::getStudentId, studentId)
                        .eq(StudentCourse::getCourseId, courseId));
        if (scCount == 0) {
            throw new BizException(403, "未选修该课程，无法参加考试");
        }

        // ② 重考门槛：已考过（次数>0）且没点重考 → 拒绝（手写 SQL #6：COUNT 聚合）
        Long attemptCount = examRecordMapper.selectAttemptCount(studentId, courseId);
        if (attemptCount > 0 && !Boolean.TRUE.equals(request.getRetake())) {
            throw new BizException("已参加过该课程考试，请点击重考");
        }

        // ③ 查题（含答案，服务端批改用；此方法只在服务端内部使用，答案不会返回给前端）
        List<Question> questions = questionMapper.selectByCourseId(courseId);
        if (questions.isEmpty()) {
            throw new BizException("该课程暂无考题");
        }

        // ④ 数量校验：答案条数必须等于题目数（缺题/多题都拒绝）
        if (request.getAnswers().size() != questions.size()) {
            throw new BizException("答案数量与题目数量不一致，请全部作答");
        }

        // ⑤ 满分在内存累加：题目已经全部加载，再查库做 SUM 是多余的数据库往返
        int totalScore = 0;
        Map<Long, Question> questionMap = new HashMap<>();
        for (Question q : questions) {
            totalScore += q.getScore();
            questionMap.put(q.getId(), q);
        }

        // ⑥ 逐题批改：比对正确答案，答对累加该题分值
        int score = 0;
        int correct = 0;
        Set<Long> seenIds = new HashSet<>();        // 防同一题提交两次（重复计分漏洞）
        for (SubmitExamRequest.AnswerItem item : request.getAnswers()) {
            Question q = questionMap.get(item.getQuestionId());
            if (q == null) {
                throw new BizException("答案中包含不存在的题目");
            }
            if (!seenIds.add(item.getQuestionId())) {
                throw new BizException("存在重复的题目答案");
            }
            if (item.getAnswer().trim().toUpperCase().equals(q.getAnswer())) {
                score += q.getScore();
                correct++;
            }
        }

        // ⑦ 保存成绩：插入新记录——重考=再插一条，历史成绩全部保留（Day 2 的设计）
        ExamRecord record = new ExamRecord();
        record.setStudentId(studentId);
        record.setCourseId(courseId);
        record.setScore(score);
        record.setTotalScore(totalScore);
        examRecordMapper.insert(record);

        // ⑧ 组装返回：分数 + 批改统计
        SubmitExamResponse response = new SubmitExamResponse();
        response.setScore(score);
        response.setTotalScore(totalScore);
        response.setCorrectCount(correct);
        response.setWrongCount(questions.size() - correct);
        return response;
    }
}
