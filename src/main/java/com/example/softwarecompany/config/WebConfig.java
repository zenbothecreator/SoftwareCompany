package com.example.softwarecompany.config;

import com.example.softwarecompany.security.AdminAuthInterceptor;
import com.example.softwarecompany.security.ClientAuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final AdminAuthInterceptor adminAuthInterceptor;
    private final ClientAuthInterceptor clientAuthInterceptor;

    public WebConfig(AdminAuthInterceptor adminAuthInterceptor, ClientAuthInterceptor clientAuthInterceptor) {
        this.adminAuthInterceptor = adminAuthInterceptor;
        this.clientAuthInterceptor = clientAuthInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminAuthInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/login");
        registry.addInterceptor(clientAuthInterceptor)
                .addPathPatterns("/portal/**");
    }
}
