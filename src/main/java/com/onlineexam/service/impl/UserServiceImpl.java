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

 //用户服务实现：登录逻辑

 //告诉Spring,这是一个业务服务类，交给容器管理
@Service
public class UserServiceImpl implements UserService {

    //自动从容器注入需要的对象（从容器拿东西）
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private TokenStore tokenStore;

    //重写接口里约定好的登录方法
    @Override
    //接收前端传来的数据，去数据库里查对应的信息
    public LoginResponse login(LoginRequest request) {
        //LambdaQueryWrapper：用来拼查询条件的工具
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, request.getUsername()));

        //账号不存在
        if (user == null) {
            throw new BizException("账号不存在");
        }

        //密码比对，MD5加密，和数据库存的 MD5 字符串比对
        if (!user.getPassword().equals(Md5Util.encrypt(request.getPassword()))) {
            throw new BizException("密码错误");
        }

        //登录成功，调用tokenStore方法，根据用户ID，生成 token 存进 TokenStore
        String token = tokenStore.createToken(user.getId());

        //组装返回给前端：token + 角色 + 姓名
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setRole(user.getRole());
        response.setName(user.getName());
        return response;
    }
}
