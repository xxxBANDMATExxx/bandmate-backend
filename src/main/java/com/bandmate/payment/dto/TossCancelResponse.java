package com.bandmate.payment.dto;

import java.util.List;

import lombok.Data;

/**
 * TossPayments 결제 취소 API 응답 DTO
 * 
 * API 문서: https://docs.tosspayments.com/reference#결제-취소
 */
@Data
public class TossCancelResponse {
    
    /**
     * 결제 키
     */
    private String paymentKey;
    
    /**
     * 주문 ID
     */
    private String orderId;
    
    /**
     * 결제 상태
     * 취소 후에는 "CANCELED" 또는 "PARTIAL_CANCELED"
     */
    private String status;
    
    /**
     * 취소 내역 배열
     * 여러 번 부분 취소 가능하기 때문에 배열
     */
    private List<CancelInfo> cancels;
    
    /**
     * 에러 코드 (실패 시)
     */
    private String code;
    
    /**
     * 에러 메시지 (실패 시)
     */
    private String message;
    
    /**
     * 취소 정보 내부 클래스
     */
    @Data
    public static class CancelInfo {
        /**
         * 취소 금액
         */
        private Integer cancelAmount;
        
        /**
         * 취소 사유
         */
        private String cancelReason;
        
        /**
         * 취소 일시
         * ISO 8601 형식
         */
        private String canceledAt;
        
        /**
         * 취소 트랜잭션 키
         */
        private String transactionKey;
    }
}