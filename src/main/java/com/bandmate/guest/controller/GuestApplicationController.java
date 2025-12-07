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
import com.bandmate.guest.dto.GuestResponseDTO;
import com.bandmate.guest.service.GuestApplicationService;
import com.bandmate.security.model.CustomUserDetails;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api")  // ✅ 기본 경로
public class GuestApplicationController {

    private final GuestApplicationService applicationService;

    // 1. 게스트 가입 신청
    @PostMapping("/guest/apply/{guestRecruitmentPostNo}")
    public ResponseEntity<ApiResponse<GuestApplicationResponseDTO>> applyForGuest(
            @PathVariable Long guestRecruitmentPostNo,
            @RequestBody GuestApplicationRequestDTO requestDTO,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        requestDTO.setGuestRecruitmentPostNo(guestRecruitmentPostNo);
        GuestApplicationResponseDTO response = applicationService.applyForGuest(
            requestDTO, 
            userDetails.getMemberInfo().getMemberId()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(response, request.getRequestURI()));
    }

    // 2. 게스트 신청 목록 조회 (모집글 작성자용)
    // ✅ URL: /api/mypage/MyGuestManage/Detail/{no}
    @GetMapping("/mypage/MyGuestManage/Detail/{guestRecruitmentPostNo}")
    public ResponseEntity<ApiResponse<List<GuestApplicationResponseDTO>>> getApplications(
            @PathVariable Long guestRecruitmentPostNo,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {
        
        Long memberId = userDetails.getMemberInfo().getMemberId();
        
        List<GuestApplicationResponseDTO> responseList = 
            applicationService.getApplicationsByGuestPostNo(guestRecruitmentPostNo , memberId);

        return ResponseEntity.ok(ApiResponse.success(responseList, request.getRequestURI()));
    }

    // 3. 내 게스트 신청 내역 조회 (신청자용 - 내가 게스트로 지원한 내역)
    @GetMapping("/guest/applications/my") 
    public ResponseEntity<ApiResponse<List<GuestApplicationResponseDTO>>> getMyApplications(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {
        
        Long memberId = userDetails.getMemberInfo().getMemberId();
        
        return ResponseEntity.ok(ApiResponse.success(
                applicationService.getMyApplications(memberId), 
                request.getRequestURI()));
    }

    
    @GetMapping("/guest/my-status/{guestRecruitmentPostNo}")
    public ResponseEntity<ApiResponse<GuestApplicationResponseDTO>> getMyApplication(
            @PathVariable Long guestRecruitmentPostNo,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {
        
        Long memberId = userDetails.getMemberInfo().getMemberId();
        
        // 이미 만들어둔 Service/Mapper 기능을 여기서 호출해서 재사용!
        GuestApplicationResponseDTO myApplication = 
            applicationService.getMyApplicationByPostNo(guestRecruitmentPostNo, memberId);
        
        return ResponseEntity.ok(
            ApiResponse.success(myApplication, request.getRequestURI())
        );
    }
    
    // 내가 작성한 게스트 모집글 목록 조회
    @GetMapping("/guest/posts/my")
    public ResponseEntity<ApiResponse<List<GuestResponseDTO>>> getMyRecruitmentPosts(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {
        
        Long memberId = userDetails.getMemberInfo().getMemberId();
        
        // Service도 GuestResponseDTO를 반환하도록 변경됨
        List<GuestResponseDTO> responseList = 
            applicationService.getMyRecruitmentPosts(memberId);

        return ResponseEntity.ok(ApiResponse.success(responseList, request.getRequestURI()));
    }

    // 5. 게스트 신청 승인
    @PutMapping("/guest/application/{guestAplyId}/accept")
    public ResponseEntity<ApiResponse<Void>> acceptApplication(
            @PathVariable Long guestAplyId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        applicationService.acceptApplication(guestAplyId, userDetails.getMemberInfo().getMemberId());
        return ResponseEntity.ok(ApiResponse.success(null, "신청이 승인되었습니다."));
    }

    // 6. 게스트 신청 거절
    @PutMapping("/guest/application/{guestAplyId}/reject")
    public ResponseEntity<ApiResponse<Void>> rejectApplication(
            @PathVariable Long guestAplyId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        applicationService.rejectApplication(guestAplyId, userDetails.getMemberInfo().getMemberId());
        return ResponseEntity.ok(ApiResponse.success(null, "신청이 거절되었습니다."));
    }

    // 7. 게스트 신청 취소
    @DeleteMapping("/guest/application/{guestAplyId}/cancel")
    public ResponseEntity<ApiResponse<Void>> cancelApplication(
            @PathVariable Long guestAplyId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        applicationService.cancelApplication(guestAplyId, userDetails.getMemberInfo().getMemberId());
        return ResponseEntity.ok(ApiResponse.success(null, "신청이 취소되었습니다."));
    }
}