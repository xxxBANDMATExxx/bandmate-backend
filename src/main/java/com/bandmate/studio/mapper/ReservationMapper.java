package com.bandmate.studio.mapper;

import java.time.LocalDate;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.bandmate.studio.entity.Payment;
import com.bandmate.studio.entity.Reservation;
import com.bandmate.studio.entity.ReservationTimeDetail;

@Mapper
public interface ReservationMapper {

    // ==================== 개선된 부분 ====================
	
    /** 예약 등록 */
    int insertReservation(Reservation reservation);
    
    /**  예약 시간 상세 등록 */
    int insertReservationTimeDetail(ReservationTimeDetail timeDetail);
    
    /** 결제 정보 등록 */
    int insertPayment(Payment payment);
    
    /**  특정 날짜/방의 예약 목록 조회 (취소되지 않은 것만) */
    List<Reservation> getActiveReservationsByRoomSnAndDate(
    		@Param("roomSn") Long roomSn, 
    		@Param("reservationDate") LocalDate reservationDate
    		);
    
    /**  예약 시간 상세 목록 조회 */
    List<ReservationTimeDetail> getReservationTimeDetailsByReservationSn(Long reservationSn);
     
    /**  특정 예약들의 시간 상세 목록 조회 */
    List<ReservationTimeDetail> getReservationTimeDetailsByReservationSns(List<Long> reservationSns);
    
    /**  예약 조회 (reservationSn) */
    Reservation getReservationById(Long reservationSn);
    
    /**  orderId로 예약 조회 (String orderId) */    
    Reservation getReservationByOrderId(String orderId);
    
    /**  예약 상태 수정 */
    int editReservationStatusCode(Reservation reservation);
    
    /**  내 예약 목록 조회 (구매자) */
    List<Reservation> getMyReservations(
    		@Param("memberId") Long memberId,
    		@Param("statusCode") String statusCode,
    		@Param("startDate") String startDate,
    		@Param("endDate") String endDate
    		);
    
    /** 결제 내역 조회 */
    Payment getPaymentByReservationSn(Long reservationSn);
    
    // ==================== 아직 모르는 부분 ====================
    
    // 스튜디오별 예약 목록 조회 (판매자)
    List<Reservation> getStudioReservations(
        @Param("studioSn") Long studioSn,
        @Param("statusCode") String statusCode,
        @Param("date") String date,
        @Param("roomSn") Long roomSn
    );
    
    // 예약 업데이트 (취소 처리용)
    int updateReservation(Reservation reservation);
    
    // 오늘의 예약 목록 조회 (판매자)
    List<Reservation> getTodayReservations(@Param("studioSn") Long studioSn);
    
    // 오늘 예약 수 조회
    Integer countTodayReservations(@Param("studioSn") Long studioSn);
    
    // 이번 달 예약 수 조회
    Integer countMonthlyReservations(@Param("studioSn") Long studioSn);
    
    // 이번 달 매출 조회
    Integer sumMonthlyRevenue(@Param("studioSn") Long studioSn);
    
}