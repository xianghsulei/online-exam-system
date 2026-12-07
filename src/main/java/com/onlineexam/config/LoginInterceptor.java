package com.onlineexam.config;

import com.onlineexam.common.BizException;
import com.onlineexam.common.TokenStore;
import com.onlineexam.entity.User;
import com.onlineexam.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 登录鉴权拦截器 —— 所有鉴权逻辑的唯一入口
 *
 * 通过 WebConfig 注册，拦截 /teacher/** 和 /student/** 两个业务前缀：
 * 1. 校验 token 有效性（未登录/过期 → 401）
 * 2. 按路径前缀校验角色（教师接口只能教师访问 → 403）
 * 3. 校验通过后把当前用户放进 request，业务接口直接取用，无需再查库
 *
 * 业务接口（Controller/Service）里不写任何鉴权代码，全部集中在这里 ——
 * 避免上一个项目"鉴权逻辑分散在每个接口"的问题
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Autowired
    private TokenStore tokenStore;

    @Autowired
    private UserMapper userMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // ① 从请求头取 token（Apifox 里在 Header 加 token 参数）
        String token = request.getHeader("token");
        if (token == null || token.isEmpty()) {
            throw new BizException(401, "未登录，请先登录");
        }

        // ② token 换 userId（内存 TokenStore 里查，查不到说明 token 无效或过期）
        Long userId = tokenStore.getUserId(token);
        if (userId == null) {
            throw new BizException(401, "登录已过期，请重新登录");
        }

        // ③ 查数据库拿到完整用户信息（含 role）
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(401, "用户不存在");
        }

        // ④ 按路径前缀校验角色：requestURI 包含 /api 前缀（context-path）
        String uri = request.getRequestURI();
        if (uri.startsWith("/api/teacher/") && !"teacher".equals(user.getRole())) {
            throw new BizException(403, "无权限访问教师端接口");
        }
        if (uri.startsWith("/api/student/") && !"student".equals(user.getRole())) {
            throw new BizException(403, "无权限访问学生端接口");
        }

        // ⑤ 把当前用户放进 request，业务接口用 @RequestAttribute 直接取
        request.setAttribute("currentUser", user);

        return true;    // 放行，进入业务接口
    }
}
