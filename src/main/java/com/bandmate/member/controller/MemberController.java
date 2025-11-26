package com.bandmate.member.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.bandmate.common.response.ApiResponse;
import com.bandmate.member.dto.NicknameCheckRequest;
import com.bandmate.member.dto.MemberProfileResponse;
import com.bandmate.member.dto.MemberProfileUpdateRequest;
import com.bandmate.member.service.MemberService;
import com.bandmate.security.model.CustomUserDetails;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/member")
@RequiredArgsConstructor
@Validated
@Slf4j
public class MemberController {
    
    private final MemberService memberService;
    
    /**
     * 마이페이지 프로필 조회
     * GET /api/member/profile
     */
    @GetMapping("/profile")
    @PreAuthorize("hasRole('ROLE_USER')")
    public ResponseEntity<ApiResponse<MemberProfileResponse>> getMemberProfile(
            HttpServletRequest request,
            Authentication authentication) {
        
        var memberInfo = (CustomUserDetails) authentication.getPrincipal();
        String memberEmail = memberInfo.getMemberInfo().getMemberEmail();
        
        log.info("프로필 조회 - 인증받은 객체: {}", memberInfo);
        
        MemberProfileResponse profile = memberService.getMemberProfile(memberEmail);
        
        return ResponseEntity.ok(ApiResponse.success(profile, request.getRequestURI()));
    }
    
    /**
     * 프로필 정보 수정
     * PUT /api/member/profile
     */
    @PutMapping("/profile")
    @PreAuthorize("hasRole('ROLE_USER')")
    public ResponseEntity<ApiResponse<Void>> updateProfile(
            @Valid @RequestBody MemberProfileUpdateRequest updateRequest,
            HttpServletRequest request,
            Authentication authentication) {
        
        var memberInfo = (CustomUserDetails) authentication.getPrincipal();
        String memberEmail = memberInfo.getMemberInfo().getMemberEmail();
        
        log.info("프로필 수정 - 인증받은 객체: {}", memberInfo);
        
        memberService.updateProfile(memberEmail, updateRequest);
        
        return ResponseEntity.ok(ApiResponse.success(null, "프로필이 수정되었습니다."));
    }
    
    /**
     * 닉네임 중복 확인
     * POST /api/member/check-nickname
     */
    @PostMapping("/check-nickname")
    @PreAuthorize("hasRole('ROLE_USER')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkNickname(
            @Valid @RequestBody NicknameCheckRequest nicknameRequest,
            HttpServletRequest request,
            Authentication authentication) {
        
        var memberInfo = (CustomUserDetails) authentication.getPrincipal();
        String memberEmail = memberInfo.getMemberInfo().getMemberEmail();
        
        log.info("닉네임 중복 확인 - 인증받은 객체: {}", memberInfo);
        
        // 이메일로 memberId 조회
        MemberProfileResponse profile = memberService.getMemberProfile(memberEmail);
        boolean available = memberService.isNicknameAvailable(nicknameRequest.memberNickname(), profile.memberId());
        
        var response = new HashMap<String, Object>();
        response.put("available", available);
        response.put("message", available ? "사용 가능한 닉네임입니다." : "이미 사용 중인 닉네임입니다.");
        
        return ResponseEntity.ok(ApiResponse.success(response, request.getRequestURI()));
    }
    
    /**
     * 프로필 이미지 업로드
     * POST /api/member/profile-image
     */
    @PostMapping("/profile-image")
    @PreAuthorize("hasRole('ROLE_USER')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> uploadProfileImage(
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request,
            Authentication authentication) {
        
        var memberInfo = (CustomUserDetails) authentication.getPrincipal();
        String memberEmail = memberInfo.getMemberInfo().getMemberEmail();
        
        log.info("프로필 이미지 업로드 - 인증받은 객체: {}", memberInfo);
        
        // TODO: 팀원의 FileService 사용하여 이미지 업로드
        // List<String> fileNos = fileService.saveFiles(
        //     Arrays.asList(file),
        //     String.valueOf(memberId),
        //     "MEMBER_PROFILE",
        //     "COMMON"
        // );
        // Long profileFileId = Long.parseLong(fileNos.get(0));
        // memberService.updateProfileFileId(memberEmail, profileFileId);
        
        var response = new HashMap<String, Object>();
        response.put("success", true);
        response.put("message", "프로필 이미지가 업로드되었습니다.");
        // response.put("profileFileId", profileFileId);
        
        return ResponseEntity.ok(ApiResponse.success(response, request.getRequestURI()));
    }
    
    /**
     * 특정 회원 프로필 조회 (공개 정보)
     * GET /api/member/{mbrId}
     */
    @GetMapping("/{mbrId}")
    public ResponseEntity<ApiResponse<MemberProfileResponse>> getMemberById(
            @PathVariable Long mbrId,
            HttpServletRequest request) {
        
        log.info("회원 프로필 조회 - mbrId: {}", mbrId);
        
        MemberProfileResponse profile = memberService.getMemberProfileById(mbrId);
        
        return ResponseEntity.ok(ApiResponse.success(profile, request.getRequestURI()));
    }
    
    
}