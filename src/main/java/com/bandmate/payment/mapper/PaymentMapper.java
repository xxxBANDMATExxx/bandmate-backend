package com.bandmate.payment.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.bandmate.payment.entity.Payment;

/**
 * 결제 Mapper 인터페이스
 */
@Mapper
public interface PaymentMapper {
    
    /**
     * 결제 정보 저장
     * 
     * @param payment 결제 정보
     * @return 저장된 행 수
     */
    int insertPayment(Payment payment);
    
    /**
     * 예약 일련번호로 결제 정보 조회
     * 
     * @param reservationSerialNumber 예약 일련번호
     * @return 결제 정보 (없으면 null)
     */
    Payment selectByReservationSn(Long reservationSerialNumber);
    
    /**
     * 결제 정보 수정
     * 
     * @param payment 수정할 결제 정보
     * @return 수정된 행 수
     */
    int updatePayment(Payment payment);
}