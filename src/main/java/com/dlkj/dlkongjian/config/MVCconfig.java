package com.dlkj.dlkongjian.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.dlkj.dlkongjian.utils.LoginInterceptor;

@Configuration
public class MVCconfig implements WebMvcConfigurer{

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 登录拦截器，拦截除登录和刷新接口以外的所有请求
        registry.addInterceptor(new LoginInterceptor())
                .excludePathPatterns("/user/refresh", "/user/login", "/user/code");
    }

    
    
}
