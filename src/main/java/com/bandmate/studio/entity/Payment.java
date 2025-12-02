package com.bandmate.studio.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 결제(STLM) 테이블 Entity
 * 
 * 테이블명: STLM
 */
@Data
public class Payment {
    
    private Long settlementSn;
    private Long reservationSn;
    private String orderId;
    private String paymentKey;
    private String transactionId;
    private Integer settlementAmount;
    private String settlementMethodCode;
    private String settlementStatusCode;
    private LocalDateTime approvalDateTime;
    private LocalDateTime refundDateTime;
    private LocalDateTime firstRegistrationDate;
    
}