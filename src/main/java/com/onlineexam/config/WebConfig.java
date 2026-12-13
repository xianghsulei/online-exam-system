package com.onlineexam.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


 //Web 配置类用来注册登录拦截器
 //指定拦截教师端和学生端所有接口；登录接口不拦截，保证用户可以先登录获取 token。

//告诉 Spring，这是一个配置类，项目启动的时候自动执行里面的配置
@Configuration
public class WebConfig implements WebMvcConfigurer {                          //SpringMVC 的自定义配置

    @Autowired
    private LoginInterceptor loginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/teacher/**", "/student/**");
    }
}
