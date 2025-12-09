package com.bandmate.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import com.bandmate.common.interceptor.CommonInterceptor;
import com.bandmate.common.interceptor.LogInterceptor;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer{

	private final LogInterceptor logInterceptor;
	private final CommonInterceptor commonInterceptor; 
	
	@Value("${file.upload.path}")
	private String fileRealPath;
	
	@Value("${file.upload.driver}")
	private String fileRealDriver;
	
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

	/**
	 * 외부 파일 경로 매핑
	 */
	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		
		String rootPath = getOSFilePath();
		
		registry.addResourceHandler("/attachment/**")
				.addResourceLocations(rootPath + fileRealPath + "/attachment/")
				.setCachePeriod(3600)
				.resourceChain(true)
				.addResolver(new PathResourceResolver());
		
		WebMvcConfigurer.super.addResourceHandlers(registry);
	}
	
	public String getOSFilePath() {
		String rootPath = "file:///";
		String os = System.getProperty("os.name").toLowerCase();
		if(os.contains("win")) {
			rootPath = "file:///" + fileRealDriver + ":";
		}else if(os.contains("linux")) {
			rootPath = "file://";
		}else if(os.contains("mac")) {
			rootPath = "file:///Users/Shared";
		}
		return rootPath;
	}
}
