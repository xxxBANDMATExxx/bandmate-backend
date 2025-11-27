package com.bandmate.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.bandmate.common.interceptor.CommonInterceptor;
import com.bandmate.common.interceptor.LogInterceptor;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer{

	private final LogInterceptor logInterceptor;
	private final CommonInterceptor commonInterceptor; 
	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		
		registry.addInterceptor(logInterceptor)
				.addPathPatterns("/**")
				.excludePathPatterns("/favicon.*")
				.excludePathPatterns("/error");
		// CommonInterceptor 등록 - 패턴 수정
		registry.addInterceptor(commonInterceptor)
				.addPathPatterns("/band/*/post/*");  // /band/{bbsType}/post/{postNo}
		
		System.out.println("인터셉터 등록 완료");
		WebMvcConfigurer.super.addInterceptors(registry);
	}

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/attachment/**")
        		.addResourceLocations("file:///D:/home/bandmate/attachment/");
		WebMvcConfigurer.super.addResourceHandlers(registry);
	}
}
