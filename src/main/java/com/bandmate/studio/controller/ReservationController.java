package com.bandmate.studio.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bandmate.common.response.ApiResponse;
import com.bandmate.security.model.CustomUserDetails;
import com.bandmate.studio.dto.AvailableTimesResponseDTO;
import com.bandmate.studio.dto.ReservationDetailResponseDTO;
import com.bandmate.studio.dto.ReservationRequestDTO;
import com.bandmate.studio.dto.ReservationResponseDTO;
import com.bandmate.studio.service.ReservationService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/studio")
public class ReservationController {

    private final ReservationService reservationService;

    /**
     * 예약 가능 시간 조회
     * GET /api/studio/rooms/{roomSn}/available-times?date=2025-11-19
     */
    @GetMapping("/rooms/{roomSn}/available-times")
    public ResponseEntity<ApiResponse<AvailableTimesResponseDTO>> getAvailableTimes(
            @PathVariable Long roomSn,
            @RequestParam String date,
            HttpServletRequest request) {
        
        AvailableTimesResponseDTO responseDTO = reservationService.getAvailableTimes(roomSn, date);
        
        return ResponseEntity.ok(ApiResponse.success(responseDTO, request.getRequestURI()));
    }

    /**
     * 예약 등록
     * POST /api/studio/reservations
     */
    @PostMapping("/reservations")
    public ResponseEntity<ApiResponse<ReservationResponseDTO>> createReservation(
            @RequestBody ReservationRequestDTO requestDTO,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {
        
        Long memberId = userDetails.getMemberInfo().getMemberId();
        ReservationResponseDTO responseDTO = reservationService.createReservation(requestDTO, memberId);
        
        return ResponseEntity.status(201).body(ApiResponse.created(responseDTO, request.getRequestURI()));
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
        ReservationDetailResponseDTO responseDTO = reservationService.getReservationDetail(reservationSn, memberId);
        
        return ResponseEntity.ok(ApiResponse.success(responseDTO, request.getRequestURI()));
    }
}