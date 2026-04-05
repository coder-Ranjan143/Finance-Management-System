package com.ranjan.fms.config;

import com.ranjan.fms.security.RequestAuthenticationInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final RequestAuthenticationInterceptor requestAuthenticationInterceptor;

    public WebConfig(RequestAuthenticationInterceptor requestAuthenticationInterceptor) {
        this.requestAuthenticationInterceptor = requestAuthenticationInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(requestAuthenticationInterceptor)
                .excludePathPatterns("/error");
    }
}
