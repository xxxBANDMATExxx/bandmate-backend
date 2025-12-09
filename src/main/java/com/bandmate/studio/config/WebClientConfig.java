package com.bandmate.studio.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {
	
    @Bean
    public WebClient webClient(TossPaymentConfig tossPaymentConfig) {
        return WebClient.builder()
                .baseUrl("https://api.tosspayments.com")
                .build();
    }
    
}
