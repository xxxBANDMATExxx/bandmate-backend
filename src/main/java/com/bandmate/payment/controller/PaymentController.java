package com.bandmate.payment.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bandmate.common.response.ApiResponse;
import com.bandmate.payment.dto.RefundRequestDTO;
import com.bandmate.payment.dto.RefundResponseDTO;
import com.bandmate.payment.service.PaymentService;
import com.bandmate.security.model.CustomUserDetails;
import com.bandmate.studio.dto.reservation.PaymentConfirmRequestDTO;
import com.bandmate.studio.dto.reservation.PaymentConfirmResponseDTO;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 결제 API 컨트롤러
 */
@RestController
@RequestMapping("/api/studio/reservations/payment")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {
    
    private final PaymentService paymentService;
    
 
    /**
     * 환불 처리
     * 
     * POST /api/studio/reservations/payment/refund
     * 
     * 예약 취소 시 자동 호출 또는 직접 호출
     * 
     * @param request 환불 요청
     * @param userDetails 로그인 사용자 정보
     * @param servletRequest HTTP 요청
     * @return 환불 응답
     */
    @PostMapping("/refund")
    public ResponseEntity<ApiResponse<RefundResponseDTO>> refundPayment(
            @RequestBody RefundRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest servletRequest) {
        
        try {
            Long memberId = userDetails.getMemberInfo().getMemberId();
            
            log.info("환불 요청: reservationSn={}, memberId={}", 
                     request.getReservationSn(), memberId);
            
            RefundResponseDTO response = paymentService.refundPayment(
                request.getReservationSn(), memberId
            );
            
            log.info("환불 완료: reservationSn={}, amount={}", 
                     response.getReservationSn(), response.getRefundAmount());
            
            return ResponseEntity.ok(
                ApiResponse.success(response, "환불이 완료되었습니다.")
            );
            
        } catch (IllegalArgumentException e) {
            // 잘못된 입력 (예약 없음, 결제 정보 없음 등)
            log.error("환불 실패 (잘못된 요청): {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(400, e.getMessage(), 
                    servletRequest.getRequestURI()));
                    
        } catch (IllegalStateException e) {
            // 잘못된 상태 (환불 불가 기간 등)
            log.error("환불 실패 (잘못된 상태): {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(400, e.getMessage(), 
                    servletRequest.getRequestURI()));
                    
        } catch (Exception e) {
            // 기타 오류 (TossPayments API 오류 등)
            log.error("환불 실패 (내부 오류): {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error(500, "환불 처리 중 오류가 발생했습니다.", 
                    servletRequest.getRequestURI()));
        }
    }
}