package com.bandmate.payment.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 결제(STLM) 테이블 Entity
 * 
 * 테이블명: STLM
 */
@Data
public class Payment {
    
    /**
     * 결제 일련번호 (PK, AUTO_INCREMENT)
     * 컬럼: STLM_SN
     */
    private Long paymentSerialNumber;
    
    /**
     * 예약 일련번호 (FK → RSVT)
     * 컬럼: RSVT_SN
     */
    private Long reservationSerialNumber;
    
    /**
     * 주문 ID
     * 컬럼: ORDR_ID
     * 예: "RSV_250511143230750"
     */
    private String orderId;
    
    /**
     * 페이먼트 키 (TossPayments가 발급)
     * 컬럼: PMT_KEY
     * 예: "tgen_20241105143230abc..."
     */
    private String paymentKey;
    
    /**
     * 트랜잭션 ID (TossPayments 내부 ID)
     * 컬럼: TRSC_ID
     */
    private String transactionId;
    
    /**
     * 결제 금액
     * 컬럼: STLM_AMT
     */
    private Integer settlementAmount;
    
    /**
     * 결제 방식 코드 (FK → COMTNCD)
     * 컬럼: STLM_MTHD_CD
     * 예: "CARD", "TRANSFER", "VIRTUAL_ACCOUNT"
     */
    private String settlementMethodCode;
    
    /**
     * 결제 상태 코드 (FK → COMTNCD)
     * 컬럼: STLM_STTS_CD
     * - COMPLETED: 결제 완료
     * - REFUNDED: 환불 완료
     */
    private String settlementStatusCode;
    
    /**
     * 승인 일시
     * 컬럼: APRV_DT
     */
    private LocalDateTime approvalDateTime;
    
    /**
     * 취소/환불 일시
     * 컬럼: RTRCN_RFND_DT
     */
    private LocalDateTime refundDateTime;
    
    /**
     * 등록 일시
     * 컬럼: FRST_REG_YMD
     */
    private LocalDateTime firstRegistrationDate;
}