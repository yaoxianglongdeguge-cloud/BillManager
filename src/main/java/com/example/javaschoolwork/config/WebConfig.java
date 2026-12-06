package com.example.javaschoolwork.config;

import com.example.javaschoolwork.infra.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private LoginInterceptor loginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 把拦截器注册进去，并设定规则
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/api/bill/**", "/api/chat/**", "/api/conversation/**")
                .excludePathPatterns("/api/auth/**");
    }
}
