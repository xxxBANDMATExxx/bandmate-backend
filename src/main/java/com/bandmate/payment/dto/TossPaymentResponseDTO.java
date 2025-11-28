package com.bandmate.payment.dto;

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
public class TossPaymentResponseDTO {
    
	// ORDR_ID (주문 ID)
    private String orderId;
    
    // PMT_KEY (페이먼트 키)
    private String paymentKey;
    
    // TRSC_ID (트랜잭션 ID)
    private String transactionKey;
    
    // STLM_AMT (결제 금액)
    private Integer totalAmount;
    
    // STLM_MTHD_CD (결제 방식)
    private String method;
    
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
    // STLM_STTS_CD (결제 상태)
    private String status;
    
    // APRV_DT (승인 일시)
    // TossPayments API는 ISO 8601 포맷 문자열로 반환합니다.
    private String approvedAt;
}