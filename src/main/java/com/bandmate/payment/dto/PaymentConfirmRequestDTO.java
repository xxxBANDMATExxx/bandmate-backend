package com.bandmate.payment.dto;

import lombok.Data;

/**
 * 결제 승인 요청 DTO
 * 
 * Frontend에서 TossPayments 결제 완료 후
 * Backend로 최종 승인 요청 시 사용
 * 
 * POST /api/studio/reservations/payment/confirm
 */
@Data
public class PaymentConfirmRequestDTO {
    
    /**
     * 주문 ID (예약 생성 시 받은 orderId)
     * 예: "RSV_250511143230750"
     */
    private String orderId;
    
    /**
     * 페이먼트 키 (TossPayments가 발급)
     * TossPayments successUrl에서 받은 값
     * 예: "tgen_20241105143230abc..."
     */
    private String paymentKey;
    
    /**
     * 결제 금액
     * TossPayments successUrl에서 받은 값
     * 예: 150000
     */
    private Integer amount;
}