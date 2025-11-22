package com.bandmate.guest.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bandmate.common.response.ApiResponse;
import com.bandmate.guest.dto.GuestApplicationRequestDTO;
import com.bandmate.guest.dto.GuestApplicationResponseDTO;
import com.bandmate.guest.service.GuestApplicationService;
import com.bandmate.security.model.CustomUserDetails;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/guest")
public class GuestApplicationController {

    private final GuestApplicationService applicationService;

    /**
     * 게스트 신청
     */
    @PostMapping("/{guestRecruitmentPostNo}/apply")
    public ResponseEntity<ApiResponse<GuestApplicationResponseDTO>> applyForGuest(
            @PathVariable Long guestRecruitmentPostNo,
            @RequestBody GuestApplicationRequestDTO requestDTO,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        try {
            Long memberId = userDetails.getMemberInfo().getMemberId();
            requestDTO.setGuestRecruitmentPostNo(guestRecruitmentPostNo);
            
            GuestApplicationResponseDTO response = applicationService.applyForGuest(requestDTO, memberId);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.created(response, request.getRequestURI()));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "신청 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }

    /**
     * 게스트 신청 목록 조회 (모집글 작성자용)
     */
    @GetMapping("/{guestRecruitmentPostNo}/applications")
    public ResponseEntity<ApiResponse<List<GuestApplicationResponseDTO>>> getApplications(
            @PathVariable Long guestRecruitmentPostNo,
            HttpServletRequest request) {

        List<GuestApplicationResponseDTO> applications = 
                applicationService.getApplicationsByGuestPostNo(guestRecruitmentPostNo);

        return ResponseEntity.ok(ApiResponse.success(applications, request.getRequestURI()));
    }

    /**
     * 내 게스트 신청 내역 조회
     */
    @GetMapping("/my-applications")
    public ResponseEntity<ApiResponse<List<GuestApplicationResponseDTO>>> getMyApplications(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        Long memberId = userDetails.getMemberInfo().getMemberId();
        List<GuestApplicationResponseDTO> applications = 
                applicationService.getMyApplications(memberId);

        return ResponseEntity.ok(ApiResponse.success(applications, request.getRequestURI()));
    }

    /**
     * 게스트 신청 승인
     */
    @PutMapping("/application/{guestAplyId}/accept")
    public ResponseEntity<ApiResponse<Void>> acceptApplication(
            @PathVariable Long guestAplyId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        try {
            Long memberId = userDetails.getMemberInfo().getMemberId();
            applicationService.acceptApplication(guestAplyId, memberId);

            return ResponseEntity.ok(ApiResponse.success(null, "신청이 승인되었습니다."));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "승인 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }

    /**
     * 게스트 신청 거절
     */
    @PutMapping("/application/{guestAplyId}/reject")
    public ResponseEntity<ApiResponse<Void>> rejectApplication(
            @PathVariable Long guestAplyId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        try {
            Long memberId = userDetails.getMemberInfo().getMemberId();
            applicationService.rejectApplication(guestAplyId, memberId);

            return ResponseEntity.ok(ApiResponse.success(null, "신청이 거절되었습니다."));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "거절 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }

    /**
     * 게스트 신청 취소 (신청자가 직접)
     */
    @DeleteMapping("/application/{guestAplyId}/cancel")
    public ResponseEntity<ApiResponse<Void>> cancelApplication(
            @PathVariable Long guestAplyId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        try {
            Long memberId = userDetails.getMemberInfo().getMemberId();
            applicationService.cancelApplication(guestAplyId, memberId);

            return ResponseEntity.ok(ApiResponse.success(null, "신청이 취소되었습니다."));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, e.getMessage(), request.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "취소 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }
}