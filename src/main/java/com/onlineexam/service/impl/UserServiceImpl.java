package com.onlineexam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlineexam.common.BizException;
import com.onlineexam.common.TokenStore;
import com.onlineexam.dto.LoginRequest;
import com.onlineexam.dto.LoginResponse;
import com.onlineexam.entity.User;
import com.onlineexam.mapper.UserMapper;
import com.onlineexam.service.UserService;
import com.onlineexam.util.Md5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用户服务实现：登录逻辑
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private TokenStore tokenStore;

    @Override
    public LoginResponse login(LoginRequest request) {
        // ① 按账号查用户。LambdaQueryWrapper：用 lambda 方式写查询条件，
        //    好处是"用户名"用的是 User::getUsername 方法引用，改字段名时编译器会报错，不会写错列名
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, request.getUsername()));

        // ② 账号不存在
        if (user == null) {
            throw new BizException("账号不存在");
        }

        // ③ 密码比对：把输入密码算成 MD5，和数据库存的 MD5 字符串比较
        //    （比较的是密文和密文，明文永远不进内存比对，库里的密文也无需解密）
        if (!user.getPassword().equals(Md5Util.encrypt(request.getPassword()))) {
            throw new BizException("密码错误");
        }

        // ④ 登录成功：生成 token 存进 TokenStore
        String token = tokenStore.createToken(user.getId());

        // ⑤ 组装返回：token + 角色 + 姓名（前端根据 role 进不同界面）
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setRole(user.getRole());
        response.setName(user.getName());
        return response;
    }
}
