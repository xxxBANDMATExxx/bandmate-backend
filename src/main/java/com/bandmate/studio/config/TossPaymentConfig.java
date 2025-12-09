package com.bandmate.studio.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

@Data
@Configuration
@ConfigurationProperties(prefix = "toss.payment")
public class TossPaymentConfig {
    private String secretKey; // 시크릿 키
    private String baseUrl;   // https://api.tosspayments.com
    private String confirmUrl = "/v1/payments/confirm";
}