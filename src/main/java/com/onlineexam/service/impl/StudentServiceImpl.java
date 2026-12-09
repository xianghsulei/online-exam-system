package com.onlineexam.service.impl;

import com.onlineexam.common.BizException;
import com.onlineexam.dto.UpdateStudentRequest;
import com.onlineexam.entity.User;
import com.onlineexam.mapper.StudentCourseMapper;
import com.onlineexam.mapper.UserMapper;
import com.onlineexam.service.StudentService;
import com.onlineexam.vo.StudentInfoVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
}
