package com.onlineexam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlineexam.common.BizException;
import com.onlineexam.dto.UpdateStudentRequest;
import com.onlineexam.entity.Question;
import com.onlineexam.entity.StudentCourse;
import com.onlineexam.entity.User;
import com.onlineexam.mapper.QuestionMapper;
import com.onlineexam.mapper.StudentCourseMapper;
import com.onlineexam.mapper.UserMapper;
import com.onlineexam.service.StudentService;
import com.onlineexam.vo.QuestionVO;
import com.onlineexam.vo.StudentCourseVO;
import com.onlineexam.vo.StudentInfoVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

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
}
