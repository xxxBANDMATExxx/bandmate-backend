package com.bandmate.payment.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 결제 승인 응답 DTO
 * 
 * Backend가 결제 승인 처리 후
 * Frontend로 반환하는 응답
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentConfirmResponseDTO {
    
    /**
     * 예약 일련번호
     */
    private Long reservationSn;
    
    /**
     * 주문 ID
     */
    private String orderId;
    
    /**
     * 예약 상태 (CONFIRMED)
     */
    private String reservationStatus;
    
    /**
     * 결제 정보
     */
    private PaymentInfo payment;
    
    /**
     * 예약 정보
     */
    private ReservationInfo reservation;
    
    /**
     * 결제 정보 내부 클래스
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentInfo {
        /**
         * 결제 일련번호
         */
        private Long paymentSn;
        
        /**
         * 페이먼트 키
         */
        private String paymentKey;
        
        /**
         * 트랜잭션 ID
         */
        private String transactionId;
        
        /**
         * 결제 금액
         */
        private Integer paymentAmount;
        
        /**
         * 결제 방식
         * 예: "카드", "계좌이체"
         */
        private String paymentMethod;
        
        /**
         * 결제 상태
         * 예: "COMPLETED"
         */
        private String paymentStatus;
        
        /**
         * 승인 일시
         */
        private LocalDateTime approvalDateTime;
    }
    
    /**
     * 예약 정보 내부 클래스
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReservationInfo {
        /**
         * 예약 일련번호
         */
        private Long reservationSn;
        
        /**
         * 방 이름
         */
        private String roomName;
        
        /**
         * 스튜디오 이름
         */
        private String studioName;
        
        /**
         * 예약 날짜
         */
        private LocalDate reservationDate;
        
        /**
         * 예약 시간 블록 목록
         */
        private List<TimeBlock> timeBlocks;
        
        /**
         * 총 금액
         */
        private Integer totalAmount;
    }
    
    /**
     * 시간 블록 내부 클래스
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimeBlock {
        /**
         * 시작 시간
         */
        private String startTime;
        
        /**
         * 종료 시간
         */
        private String endTime;
    }
}