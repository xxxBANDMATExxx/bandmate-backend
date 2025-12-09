package com.bandmate.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Spring Bean 설정
 */
@Configuration
public class AppConfig {
    
    /**
     * RestTemplate Bean 등록
     * 
     * TossPaymentsService에서 외부 API 호출 시 사용
     * 
     * @return RestTemplate 인스턴스
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}