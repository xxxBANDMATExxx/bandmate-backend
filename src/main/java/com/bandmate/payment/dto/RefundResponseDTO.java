package com.bandmate.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 환불 응답 DTO
 * 
 * Backend가 환불 처리 후
 * Frontend로 반환하는 응답
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RefundResponseDTO {
    
    /**
     * 예약 일련번호
     */
    private Long reservationSn;
    
    /**
     * 환불 금액
     */
    private Integer refundAmount;
    
    /**
     * 환불 상태
     * 예: "REFUNDED"
     */
    private String refundStatus;
    
    /**
     * 환불 일시
     */
    private String refundDateTime;
}