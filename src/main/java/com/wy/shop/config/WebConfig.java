package com.wy.shop.config;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.annotation.DbType;
import com.wy.shop.interceptor.AdminInterceptor;
import com.wy.shop.interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private FileUploadProperties properties;

    /**
     * MyBatis-Plus 分页插件
     * 必须注册，否则 Page<T> 分页不生效，会查出全部数据
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }

    // 注册拦截器
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 前台登录拦截器：保护需要登录才能访问的前台页面
        registry.addInterceptor(new LoginInterceptor())
                .addPathPatterns("/cart", "/order/**", "/profile", "/profile/update")
                .excludePathPatterns("/login", "/register", "/api/**",
                        "/css/**", "/js/**", "/images/**", "/files/**");

        // 后台管理员拦截器：保护所有 /admin/** 路径
        registry.addInterceptor(new AdminInterceptor())
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/login", "/admin/doLogin");
    }

    // 把上传目录映射为 /files/** 可访问的静态资源
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/files/**")
                .addResourceLocations("file:" + properties.getBasePath());
    }
}
