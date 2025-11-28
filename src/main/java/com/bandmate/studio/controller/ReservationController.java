package com.bandmate.studio.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bandmate.common.response.ApiResponse;
import com.bandmate.security.model.CustomUserDetails;
import com.bandmate.studio.dto.CancelReservationRequestDTO;
import com.bandmate.studio.dto.CancelReservationResponseDTO;
import com.bandmate.studio.dto.MyReservationResponseDTO;
import com.bandmate.studio.dto.ReservationDetailResponseDTO;
import com.bandmate.studio.dto.StatisticsResponseDTO;
import com.bandmate.studio.dto.StudioReservationListResponseDTO;
import com.bandmate.studio.dto.TodayReservationListResponseDTO;
import com.bandmate.studio.dto.reservation.BookedTimesResponseDTO;
import com.bandmate.studio.dto.reservation.PaymentConfirmRequestDTO;
import com.bandmate.studio.dto.reservation.PaymentConfirmResponseDTO;
import com.bandmate.studio.dto.reservation.ReservationRequestDTO;
import com.bandmate.studio.dto.reservation.ReservationResponseDTO;
import com.bandmate.studio.service.ReservationService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/studio/reservation")
public class ReservationController {

    private final ReservationService reservationService;

    /**
     * 예약 가능 시간 조회
     * GET /api/studio/room/{roomSn}/times?date=2025-11-19
     */
    @GetMapping("/{roomSn}/times")
    public ResponseEntity<ApiResponse<BookedTimesResponseDTO>> getBookedTimes(
            @PathVariable Long roomSn,
            @RequestParam String date,
            HttpServletRequest request) {
        
        BookedTimesResponseDTO responseDTO = reservationService.getBookedTimes(roomSn, date);
        
        return ResponseEntity.ok(ApiResponse.success(responseDTO, request.getRequestURI()));
    }

    /**
     * 예약 생성
     * POST /api/studio/reservation/create
     */
    @PostMapping("/create")
    public ResponseEntity<ApiResponse<ReservationResponseDTO>> createReservation(
            @RequestBody ReservationRequestDTO requestDTO,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {
        
        Long memberId = userDetails.getMemberInfo().getMemberId();
        ReservationResponseDTO responseDTO = reservationService.createReservation(requestDTO, memberId);
        
        return ResponseEntity.status(201).body(ApiResponse.created(responseDTO, request.getRequestURI()));
    }
    
    /**
     * 결제 승인(예약 확정)
     * POST /api/studio/reservation/confirm
     */
    @PostMapping("/confirm")
    public ResponseEntity<ApiResponse<PaymentConfirmResponseDTO>> confirmPayment(
            @RequestBody PaymentConfirmRequestDTO request,
            HttpServletRequest servletRequest) {
        
        try {
            PaymentConfirmResponseDTO response = reservationService.confirmPayment(
                request.getOrderId(),
                request.getPaymentKey(),
                request.getAmount()
            );
            
            return ResponseEntity.ok(
                ApiResponse.success(response, "결제가 완료되었습니다.")
            );
            
        } catch (IllegalArgumentException e) {
            // 잘못된 입력 (예약 없음, 금액 불일치 등)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(400, e.getMessage(), 
                    servletRequest.getRequestURI()));
                    
        } catch (IllegalStateException e) {
            // 잘못된 상태 (이미 결제 완료 등)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(400, e.getMessage(), 
                    servletRequest.getRequestURI()));
                    
        } catch (Exception e) {
            // 기타 오류 (TossPayments API 오류 등)
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error(500, "결제 처리 중 오류가 발생했습니다.", 
                    servletRequest.getRequestURI()));
        }
    }    
    
    /**
     * 예약 상세 조회
     * GET /api/studio/reservations/{reservationSn}
     */
    @GetMapping("/reservations/{reservationSn}")
    public ResponseEntity<ApiResponse<ReservationDetailResponseDTO>> getReservationDetail(
            @PathVariable Long reservationSn,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {
        
        Long memberId = userDetails.getMemberInfo().getMemberId();
        String nickname = userDetails.getMemberInfo().getMemberNickname();
        String email = userDetails.getMemberInfo().getMemberEmail();
        
        ReservationDetailResponseDTO responseDTO = reservationService.getReservationDetail(
            reservationSn, 
            memberId,
            nickname,
            email
        );
        
        return ResponseEntity.ok(ApiResponse.success(responseDTO, request.getRequestURI()));
    }
    
    
    /**
     * 내 예약 목록 조회 (구매자)
     * GET /api/studio/reservations/my?status=전체&startDate=2025-01-01&endDate=2025-12-31
     */
    @GetMapping("/reservations/my")
    public ResponseEntity<ApiResponse<List<MyReservationResponseDTO>>> getMyReservations(
            @RequestParam(required = false, defaultValue = "전체") String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {
        
        Long memberId = userDetails.getMemberInfo().getMemberId();
        List<MyReservationResponseDTO> responseDTO = reservationService.getMyReservations(
            memberId, status, startDate, endDate
        );
        
        return ResponseEntity.ok(ApiResponse.success(responseDTO, request.getRequestURI()));
    }

    /**
     * 스튜디오별 예약 목록 조회 (판매자)
     * GET /api/studio/{studioSn}/reservations?status=전체&date=2025-11-19&roomSn=1
     */
    @GetMapping("/{studioSn}/reservations")
    public ResponseEntity<ApiResponse<StudioReservationListResponseDTO>> getStudioReservations(
            @PathVariable Long studioSn,
            @RequestParam(required = false, defaultValue = "전체") String status,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) Long roomSn,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {
        
        Long memberId = userDetails.getMemberInfo().getMemberId();
        StudioReservationListResponseDTO responseDTO = reservationService.getStudioReservations(
            studioSn, memberId, status, date, roomSn
        );
        
        return ResponseEntity.ok(ApiResponse.success(responseDTO, request.getRequestURI()));
    }

    /**
     * 예약 취소
     * PATCH /api/studio/reservations/{reservationSn}/cancel
     */
    @PatchMapping("/reservations/{reservationSn}/cancel")  // ✅ PATCH 또는 PUT
    public ResponseEntity<ApiResponse<CancelReservationResponseDTO>> cancelReservation(
            @PathVariable Long reservationSn,
            @RequestBody(required = false) CancelReservationRequestDTO requestDTO,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {
        
        Long memberId = userDetails.getMemberInfo().getMemberId();
        String cancelReason = (requestDTO != null) ? requestDTO.getCancelReason() : null;
        
        CancelReservationResponseDTO responseDTO = reservationService.cancelReservation(
            reservationSn, memberId, cancelReason
        );
        
        return ResponseEntity.ok(ApiResponse.success(responseDTO, "예약이 취소되었습니다."));
    }

    /**
     * 오늘의 예약 현황 (판매자)
     * GET /api/studio/{studioSn}/reservations/today
     */
    @GetMapping("/{studioSn}/reservations/today")
    public ResponseEntity<ApiResponse<TodayReservationListResponseDTO>> getTodayReservations(
            @PathVariable Long studioSn,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {
        
        Long memberId = userDetails.getMemberInfo().getMemberId();
        TodayReservationListResponseDTO responseDTO = reservationService.getTodayReservations(
            studioSn, memberId
        );
        
        return ResponseEntity.ok(ApiResponse.success(responseDTO, request.getRequestURI()));
    }

    /**
     * 스튜디오 통계 (판매자)
     * GET /api/studio/{studioSn}/statistics
     */
    @GetMapping("/{studioSn}/statistics")
    public ResponseEntity<ApiResponse<StatisticsResponseDTO>> getStudioStatistics(
            @PathVariable Long studioSn,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {
        
        Long memberId = userDetails.getMemberInfo().getMemberId();
        StatisticsResponseDTO responseDTO = reservationService.getStudioStatistics(
            studioSn, memberId
        );
        
        return ResponseEntity.ok(ApiResponse.success(responseDTO, request.getRequestURI()));
    }
    
}