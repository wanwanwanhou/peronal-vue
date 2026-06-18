package com.campus.activity.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置 —— 注册拦截器 & 静态资源映射
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final JwtInterceptor jwtInterceptor;

    /**
     * 需要拦截的路由
     */
    private static final String[] NEED_AUTH = {
            "/api/user/**",
            "/api/activity/**",
            "/api/admin/**"
    };

    /**
     * 放行的路由
     */
    private static final String[] EXCLUDE = {
            "/api/auth/**",
            "/api/category/**",
            "/api/uploads/**",   // 头像、海报等静态资源
            "/api/activity/list",     // 活动列表公开
            "/api/activity/detail/**", // 活动详情公开
            "/api/activity/stats"     // 活动统计公开
    };

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns(NEED_AUTH)
                .excludePathPatterns(EXCLUDE);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 将本地上传目录映射为静态资源
        registry.addResourceHandler("/api/uploads/**")
                .addResourceLocations("file:uploads/");
    }
}
