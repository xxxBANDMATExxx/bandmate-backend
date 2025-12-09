package com.bandmate.common.config;

import java.util.Base64;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

/**
 * TossPayments API 설정 클래스
 * application.yml의 toss.payments 설정을 자동으로 매핑
 */
@Component
@ConfigurationProperties(prefix = "toss.payments")
@Data
public class TossPaymentsConfig {
    
    /**
     * 클라이언트 키 (Frontend에서 사용)
     * 예: test_gck_docs_Ovk5rk1EwkEbP0W43n07xlzm
     */
    private String clientKey;
    
    /**
     * 시크릿 키 (Backend에서만 사용)
     * 예: test_gsk_docs_OaPz8L5KdmQXkzRz3y47BMw6
     * ⚠️ 절대 Frontend로 노출하면 안 됨!
     */
    private String secretKey;
    
    /**
     * TossPayments API 기본 URL
     * 예: https://api.tosspayments.com
     */
    private String apiUrl;
    
    /**
     * Base64 인코딩된 Authorization 헤더 생성
     * 
     * TossPayments API는 Basic Authentication 사용
     * 형식: "Basic {Base64(secretKey:)}"
     * 
     * @return Authorization 헤더 값
     */
    public String getAuthorizationHeader() {
        // secretKey 뒤에 콜론(:)을 붙여서 인코딩
        String credentials = secretKey + ":";
        String encodedCredentials = Base64.getEncoder()
            .encodeToString(credentials.getBytes());
        
        return "Basic " + encodedCredentials;
    }
}