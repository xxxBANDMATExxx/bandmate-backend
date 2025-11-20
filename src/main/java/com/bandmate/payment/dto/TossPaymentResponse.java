package com.bandmate.payment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

/**
 * TossPayments 결제 승인 API 응답 DTO
 * 
 * API 문서: https://docs.tosspayments.com/reference#결제-승인
 * 
 * 실제 응답에는 더 많은 필드가 있지만,
 * 필요한 필드만 선택적으로 매핑
 */
@Data
public class TossPaymentResponse {
    
    /**
     * 결제 키 (TossPayments가 발급한 고유 키)
     * 환불 시 이 키로 취소 요청
     */
    private String paymentKey;
    
    /**
     * 주문 ID (우리가 생성한 orderId)
     * 예: "RSV_250511143230750"
     */
    private String orderId;
    
    /**
     * 결제 상태
     * - READY: 결제 준비
     * - IN_PROGRESS: 결제 진행 중
     * - WAITING_FOR_DEPOSIT: 입금 대기 (가상계좌)
     * - DONE: 결제 완료
     * - CANCELED: 결제 취소
     * - PARTIAL_CANCELED: 부분 취소
     * - ABORTED: 결제 승인 실패
     * - EXPIRED: 결제 만료
     */
    private String status;
    
    /**
     * 트랜잭션 키 (TossPayments 내부 트랜잭션 ID)
     * 로그 추적 및 디버깅용
     */
    @JsonProperty("transactionKey")
    private String transactionKey;
    
    /**
     * 결제 금액
     */
    private Integer totalAmount;
    
    /**
     * 결제 방식
     * - 카드: "카드"
     * - 가상계좌: "가상계좌"
     * - 계좌이체: "계좌이체"
     * - 휴대폰: "휴대폰"
     * - 상품권: "상품권"
     * - 간편결제: "간편결제"
     */
    private String method;
    
    /**
     * 결제 승인 일시
     * ISO 8601 형식: "2025-11-18T14:32:30+09:00"
     */
    private String approvedAt;
    
    /**
     * 카드 정보 (결제 방식이 카드일 경우)
     */
    private CardInfo card;
    
    /**
     * 에러 코드 (실패 시)
     */
    private String code;
    
    /**
     * 에러 메시지 (실패 시)
     */
    private String message;
    
    /**
     * 카드 정보 내부 클래스
     */
    @Data
    public static class CardInfo {
        /**
         * 카드사 이름
         * 예: "신한", "KB국민", "현대"
         */
        private String company;
        
        /**
         * 카드 번호 (마스킹)
         * 예: "433012******1234"
         */
        private String number;
        
        /**
         * 할부 개월 수
         * 0: 일시불
         */
        private Integer installmentPlanMonths;
        
        /**
         * 카드 타입
         * - 신용: "신용"
         * - 체크: "체크"
         * - 기프트: "기프트"
         */
        private String cardType;
    }
}