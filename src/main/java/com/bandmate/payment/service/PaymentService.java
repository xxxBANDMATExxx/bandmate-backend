package com.bandmate.payment.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bandmate.payment.dto.PaymentConfirmResponseDTO;
import com.bandmate.payment.dto.RefundResponseDTO;
import com.bandmate.payment.dto.TossCancelResponse;
import com.bandmate.payment.dto.TossPaymentResponse;
import com.bandmate.payment.entity.Payment;
import com.bandmate.payment.mapper.PaymentMapper;
import com.bandmate.studio.entity.Reservation;
import com.bandmate.studio.entity.ReservationTimeDetail;
import com.bandmate.studio.entity.Studio;
import com.bandmate.studio.entity.StudioRoom;
import com.bandmate.studio.mapper.ReservationMapper;
import com.bandmate.studio.mapper.StudioMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 결제 비즈니스 로직 서비스
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class PaymentService {
    
    private final ReservationMapper reservationMapper;
    private final PaymentMapper paymentMapper;
    private final StudioMapper studioMapper;
    private final TossPaymentsService tossPaymentsService;
    
    /**
     * 결제 승인
     * 
     * 흐름:
     * 1. 예약 검증 (존재, 상태, 금액)
     * 2. TossPayments API 호출 (최종 승인)
     * 3. 예약 상태 변경 (PENDING_PAYMENT → CONFIRMED)
     * 4. 결제 정보 저장
     * 5. 응답 DTO 생성
     * 
     * @param orderId 주문 ID
     * @param paymentKey TossPayments 결제 키
     * @param amount 결제 금액
     * @return 결제 승인 응답
     */
    public PaymentConfirmResponseDTO confirmPayment(
            String orderId, String paymentKey, int amount) {
        
        // 1. 예약 검증
        Reservation reservation = validateReservationForPayment(orderId, amount);
        
        // 2. TossPayments API 호출 (최종 승인)
        TossPaymentResponse tossResponse = tossPaymentsService.confirmPayment(
            paymentKey, orderId, amount
        );
        
        // 3. 예약 상태 변경 (PENDING_PAYMENT → CONFIRMED)
        reservation.setReservationStatusCode("CONFIRMED");
        reservationMapper.updateReservation(reservation);
        log.info("예약 상태 변경 완료: reservationSn={}, status=CONFIRMED", 
                 reservation.getReservationSn());
        
        // 4. 결제 정보 저장
        Payment payment = createPaymentFromTossResponse(reservation, tossResponse);
        paymentMapper.insertPayment(payment);
        log.info("결제 정보 저장 완료: paymentSn={}", payment.getPaymentSerialNumber());
        
        // 5. 응답 DTO 생성
        return convertToPaymentConfirmDTO(reservation, payment);
    }
    
    /**
     * 환불 처리
     * 
     * 흐름:
     * 1. 예약 및 결제 조회
     * 2. 권한 및 환불 가능 여부 검증
     * 3. TossPayments API 호출 (환불)
     * 4. 예약 상태 변경 (CONFIRMED → CANCELED)
     * 5. 결제 상태 변경 (COMPLETED → REFUNDED)
     * 6. 응답 DTO 생성
     * 
     * @param reservationSn 예약 일련번호
     * @param memberId 회원 ID (취소자)
     * @return 환불 응답
     */
    public RefundResponseDTO refundPayment(Long reservationSn, Long memberId) {
        // 1. 예약 및 결제 조회
        Reservation reservation = reservationMapper.getReservationById(reservationSn);
        if (reservation == null) {
            throw new IllegalArgumentException("존재하지 않는 예약입니다.");
        }
        
        Payment payment = paymentMapper.selectByReservationSn(reservationSn);
        if (payment == null) {
            throw new IllegalArgumentException("결제 정보를 찾을 수 없습니다.");
        }
        
        // 2. 권한 및 환불 가능 여부 검증
        validateRefundPermission(reservation, memberId);
        
        // 3. TossPayments API 호출 (환불)
        String cancelReason = "고객 요청";
        TossCancelResponse tossResponse = tossPaymentsService.cancelPayment(
            payment.getPaymentKey(), cancelReason
        );
        
        // 4. 예약 상태 변경 (CONFIRMED → CANCELED)
        reservation.setReservationStatusCode("CANCELED");
        reservation.setCancelMemberId(memberId);
        reservation.setCancelDateTime(LocalDateTime.now());
        reservationMapper.updateReservation(reservation);
        log.info("예약 취소 완료: reservationSn={}", reservationSn);
        
        // 5. 결제 상태 변경 (COMPLETED → REFUNDED)
        payment.setSettlementStatusCode("REFUNDED");
        payment.setRefundDateTime(LocalDateTime.now());
        paymentMapper.updatePayment(payment);
        log.info("환불 처리 완료: paymentSn={}", payment.getPaymentSerialNumber());
        
        // 6. 응답 DTO 생성
        return new RefundResponseDTO(
            reservationSn,
            payment.getSettlementAmount(),
            "REFUNDED",
            LocalDateTime.now().toString()
        );
    }
    
    // ============================================
    // 🔧 Private 메서드들
    // ============================================
    
    /**
     * 결제용 예약 검증
     * 
     * @param orderId 주문 ID
     * @param amount 결제 금액
     * @return 검증된 예약
     */
    private Reservation validateReservationForPayment(String orderId, int amount) {
        // 1. 예약 존재 여부 확인
        Reservation reservation = reservationMapper.getReservationByOrderId(orderId);
        if (reservation == null) {
            throw new IllegalArgumentException("존재하지 않는 주문입니다: " + orderId);
        }
        
        // 2. 예약 상태 확인 (PENDING_PAYMENT만 결제 가능)
        if (!"PENDING_PAYMENT".equals(reservation.getReservationStatusCode())) {
            throw new IllegalStateException("결제 대기 중인 예약이 아닙니다. 현재 상태: " 
                + reservation.getReservationStatusCode());
        }
        
        // 3. 금액 검증
        if (reservation.getTotalAmount() != amount) {
            throw new IllegalArgumentException(
                String.format("결제 금액이 일치하지 않습니다. 예약 금액: %d, 결제 금액: %d",
                    reservation.getTotalAmount(), amount)
            );
        }
        
        log.info("예약 검증 완료: reservationSn={}, orderId={}", 
                 reservation.getReservationSn(), orderId);
        
        return reservation;
    }
    
    /**
     * 환불 권한 검증
     * 
     * @param reservation 예약
     * @param memberId 회원 ID
     */
    private void validateRefundPermission(Reservation reservation, Long memberId) {
        // 1. 권한 확인 (본인 또는 스튜디오 소유자)
        if (!reservation.getMemberId().equals(memberId)) {
            // 스튜디오 소유자인지 확인
            Long roomSn = reservation.getRoomSn();
            List<StudioRoom> rooms = studioMapper.getStudioRoomsInfoById(roomSn);
            
            if (rooms == null || rooms.isEmpty()) {
                throw new IllegalArgumentException("방 정보를 찾을 수 없습니다.");
            }
            
            StudioRoom room = rooms.get(0);
            Studio studio = studioMapper.getStudioInfoById(room.getStudioSn());
            
            if (studio == null || !studio.getMbrId().equals(memberId)) {
                // 본인도 아니고 스튜디오 소유자도 아님
                throw new IllegalArgumentException("본인 또는 스튜디오 소유자만 취소할 수 있습니다.");
            }
            
            log.info("스튜디오 소유자의 예약 취소: studioSn={}, ownerId={}", 
                     studio.getStudioSn(), memberId);
        }
        
        // 2. 환불 가능 기간 확인 (예약 당일 또는 지난 예약은 환불 불가)
        LocalDate reservationDate = reservation.getReservationDate();
        LocalDate today = LocalDate.now();
        
        if (reservationDate.isBefore(today) || reservationDate.isEqual(today)) {
            throw new IllegalStateException("당일 또는 지난 예약은 환불이 불가능합니다.");
        }
        
        log.info("환불 권한 검증 완료: reservationSn={}, memberId={}", 
                 reservation.getReservationSn(), memberId);
    }
    
    /**
     * TossPayments 응답으로부터 Payment Entity 생성
     * 
     * @param reservation 예약
     * @param tossResponse TossPayments 응답
     * @return Payment Entity
     */
    private Payment createPaymentFromTossResponse(
            Reservation reservation, TossPaymentResponse tossResponse) {
        
        Payment payment = new Payment();
        payment.setReservationSerialNumber(reservation.getReservationSn());
        payment.setOrderId(tossResponse.getOrderId());
        payment.setPaymentKey(tossResponse.getPaymentKey());
        payment.setTransactionId(tossResponse.getTransactionKey());
        payment.setSettlementAmount(tossResponse.getTotalAmount());
        
        // 결제 방식 코드 변환
        String methodCode = convertPaymentMethodToCode(tossResponse.getMethod());
        payment.setSettlementMethodCode(methodCode);
        
        payment.setSettlementStatusCode("COMPLETED");
        
        // approvedAt 파싱 (ISO 8601 → LocalDateTime)
        LocalDateTime approvedAt = parseApprovedAt(tossResponse.getApprovedAt());
        payment.setApprovalDateTime(approvedAt);
        
        return payment;
    }
    
    /**
     * 결제 방식을 코드로 변환
     * 
     * @param method TossPayments 결제 방식
     * @return 결제 방식 코드
     */
    private String convertPaymentMethodToCode(String method) {
        if (method == null) return "CARD";
        
        switch (method) {
            case "카드": return "CARD";
            case "가상계좌": return "VIRTUAL_ACCOUNT";
            case "계좌이체": return "TRANSFER";
            case "휴대폰": return "MOBILE_PHONE";
            case "상품권": return "GIFT_CERTIFICATE";
            default: return "CARD";
        }
    }
    
    /**
     * ISO 8601 형식의 문자열을 LocalDateTime으로 파싱
     * 
     * @param approvedAt ISO 8601 문자열 (예: "2025-11-18T14:32:30+09:00")
     * @return LocalDateTime
     */
    private LocalDateTime parseApprovedAt(String approvedAt) {
        try {
            // ISO 8601 형식 파싱
            return LocalDateTime.parse(approvedAt, 
                DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        } catch (Exception e) {
            log.warn("승인 일시 파싱 실패, 현재 시간 사용: {}", approvedAt);
            return LocalDateTime.now();
        }
    }
    
    /**
     * 결제 승인 응답 DTO 생성
     * 
     * @param reservation 예약
     * @param payment 결제
     * @return 결제 승인 응답 DTO
     */
    private PaymentConfirmResponseDTO convertToPaymentConfirmDTO(
            Reservation reservation, Payment payment) {
        
        // 예약 시간 상세 조회
        List<ReservationTimeDetail> timeDetails = 
            reservationMapper.getReservationTimeDetailsByReservationSn(
                reservation.getReservationSn()
            );
        
        // 시간 블록 변환
        List<PaymentConfirmResponseDTO.TimeBlock> timeBlocks = timeDetails.stream()
            .map(detail -> new PaymentConfirmResponseDTO.TimeBlock(
                detail.getReservationBeginningTime().toString(),
                detail.getReservationEndTime().toString()
            ))
            .collect(Collectors.toList());
        
        // 방 정보 조회
        Long roomSn = reservation.getRoomSn();
        List<StudioRoom> rooms = studioMapper.getStudioRoomsInfoById(roomSn);
        StudioRoom room = rooms.get(0);
        
        // 스튜디오 정보 조회
        Studio studio = studioMapper.getStudioInfoById(room.getStudioSn());
        String studioName = studio.getStudioName();
        
        // 결제 정보
        PaymentConfirmResponseDTO.PaymentInfo paymentInfo = 
            new PaymentConfirmResponseDTO.PaymentInfo(
                payment.getPaymentSerialNumber(),
                payment.getPaymentKey(),
                payment.getTransactionId(),
                payment.getSettlementAmount(),
                payment.getSettlementMethodCode(),
                payment.getSettlementStatusCode(),
                payment.getApprovalDateTime()
            );
        
        // 예약 정보
        PaymentConfirmResponseDTO.ReservationInfo reservationInfo = 
            new PaymentConfirmResponseDTO.ReservationInfo(
                reservation.getReservationSn(),
                room.getRoomName(),
                studioName,
                reservation.getReservationDate(),
                timeBlocks,
                reservation.getTotalAmount()
            );
        
        return new PaymentConfirmResponseDTO(
            reservation.getReservationSn(),
            reservation.getOrderId(),
            reservation.getReservationStatusCode(),
            paymentInfo,
            reservationInfo
        );
    }
}