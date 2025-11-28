package com.bandmate.payment.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.bandmate.common.config.TossPaymentsConfig;
import com.bandmate.payment.dto.TossCancelResponse;
import com.bandmate.payment.dto.TossPaymentResponseDTO;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * TossPayments API 통신 서비스
 * 
 * 외부 API 호출만 담당
 * 비즈니스 로직은 PaymentService에서 처리
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TossPaymentsService {
    
    private final TossPaymentsConfig config;
    private final RestTemplate restTemplate;
    
    /**
     * 결제 승인
     * 
     * TossPayments API 문서:
     * https://docs.tosspayments.com/reference#결제-승인
     * 
     * @param paymentKey TossPayments가 발급한 결제 키
     * @param orderId 주문 ID
     * @param amount 결제 금액
     * @return TossPayments 응답
     * @throws RuntimeException TossPayments API 호출 실패 시
     */
    public TossPaymentResponseDTO confirmPayment(String paymentKey, String orderId, int amount) {
        String url = config.getApiUrl() + "/v1/payments/confirm";
        
        // 헤더 설정
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", config.getAuthorizationHeader());
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        // 요청 바디
        Map<String, Object> body = new HashMap<>();
        body.put("paymentKey", paymentKey);
        body.put("orderId", orderId);
        body.put("amount", amount);
        
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        
        try {
            log.info("TossPayments 승인 요청: orderId={}, amount={}", orderId, amount);
            
            ResponseEntity<TossPaymentResponseDTO> response = restTemplate.postForEntity(
                url, request, TossPaymentResponseDTO.class
            );
            
            TossPaymentResponseDTO tossResponse = response.getBody();
            log.info("TossPayments 승인 성공: paymentKey={}, status={}", 
                     tossResponse.getPaymentKey(), tossResponse.getStatus());
            
            return tossResponse;
            
        } catch (HttpClientErrorException e) {
            String errorBody = e.getResponseBodyAsString();
            log.error("TossPayments 승인 실패: {}", errorBody);
            throw new RuntimeException("결제 승인에 실패했습니다: " + errorBody);
        } catch (Exception e) {
            log.error("TossPayments API 호출 중 예외 발생", e);
            throw new RuntimeException("결제 승인 중 오류가 발생했습니다: " + e.getMessage());
        }
    }
    
    /**
     * 결제 취소 (환불)
     * 
     * TossPayments API 문서:
     * https://docs.tosspayments.com/reference#결제-취소
     * 
     * @param paymentKey TossPayments가 발급한 결제 키
     * @param cancelReason 취소 사유
     * @return TossPayments 응답
     * @throws RuntimeException TossPayments API 호출 실패 시
     */
    public TossCancelResponse cancelPayment(String paymentKey, String cancelReason) {
        String url = config.getApiUrl() + "/v1/payments/" + paymentKey + "/cancel";
        
        // 헤더 설정
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", config.getAuthorizationHeader());
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        // 요청 바디
        Map<String, Object> body = new HashMap<>();
        body.put("cancelReason", cancelReason);
        
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        
        try {
            log.info("TossPayments 취소 요청: paymentKey={}, reason={}", paymentKey, cancelReason);
            
            ResponseEntity<TossCancelResponse> response = restTemplate.postForEntity(
                url, request, TossCancelResponse.class
            );
            
            TossCancelResponse tossResponse = response.getBody();
            log.info("TossPayments 취소 성공: status={}", tossResponse.getStatus());
            
            return tossResponse;
            
        } catch (HttpClientErrorException e) {
            String errorBody = e.getResponseBodyAsString();
            log.error("TossPayments 취소 실패: {}", errorBody);
            throw new RuntimeException("결제 취소에 실패했습니다: " + errorBody);
        } catch (Exception e) {
            log.error("TossPayments API 호출 중 예외 발생", e);
            throw new RuntimeException("결제 취소 중 오류가 발생했습니다: " + e.getMessage());
        }
    }
}