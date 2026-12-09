package com.onlineexam.service.impl;

import com.onlineexam.common.BizException;
import com.onlineexam.entity.Course;
import com.onlineexam.entity.User;
import com.onlineexam.mapper.CourseMapper;
import com.onlineexam.mapper.UserMapper;
import com.onlineexam.service.TeacherService;
import com.onlineexam.vo.TeacherInfoVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 教师端服务实现
 * 注意：方法里没有任何鉴权代码——token/角色校验由 LoginInterceptor 统一完成，
 * 这里的 teacherId 来自拦截器放进 request 的当前用户，天然就是"自己"
 */
@Service
public class TeacherServiceImpl implements TeacherService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Override
    public TeacherInfoVO getInfo(Long teacherId) {
        User user = userMapper.selectById(teacherId);
        if (user == null) {
            throw new BizException("用户不存在");
        }

        // 组装 VO：同名属性自动拷贝（User → TeacherInfoVO），VO 没有 password 字段所以密码不会拷过去
        TeacherInfoVO vo = new TeacherInfoVO();
        BeanUtils.copyProperties(user, vo);

        // 教授课程：手写 SQL 查询（见 CourseMapper.selectByTeacherId）
        vo.setCourses(courseMapper.selectByTeacherId(teacherId));
        return vo;
    }

    @Override
    public List<Course> listMyCourses(Long teacherId) {
        // 按 teacherId 查询 = 天然只能查到自己教的课，不存在"看别人的课"的问题
        return courseMapper.selectByTeacherId(teacherId);
    }
}
