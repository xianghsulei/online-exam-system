package com.onlineexam.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置：注册登录拦截器
 *
 * 拦截 /teacher/** 和 /student/** 两个业务前缀的所有请求。
 * 注意：application.yml 配了 context-path: /api，
 *      但拦截器路径匹配的是"去掉 /api 之后"的路径，
 *      即 /teacher/** 实际匹配 /api/teacher/**。
 * 登录接口 /api/auth/login 不在拦截范围内，天然无需登录即可访问。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private LoginInterceptor loginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/teacher/**", "/student/**");
    }
}
