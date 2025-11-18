package com.bandmate.payment.dto;

import lombok.Data;

/**
 * 환불 요청 DTO
 * 
 * POST /api/studio/reservations/payment/refund
 */
@Data
public class RefundRequestDTO {
    
    /**
     * 예약 일련번호
     */
    private Long reservationSn;
    
    /**
     * 취소 사유 (선택)
     */
    private String cancelReason;
}