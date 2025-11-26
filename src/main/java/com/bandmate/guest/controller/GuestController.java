package com.bandmate.guest.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.bandmate.common.response.ApiResponse;
import com.bandmate.file.util.FilesUtils;
import com.bandmate.guest.dto.GuestRequestDTO;
import com.bandmate.guest.dto.GuestResponseDTO;
import com.bandmate.guest.service.GuestService;
import com.bandmate.security.model.CustomUserDetails;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/guest")
public class GuestController {

    private final GuestService guestService;
    private final FilesUtils filesUtils;

    // 1. 게스트 모집글 작성
    @PostMapping(value = "/write", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<GuestResponseDTO>> writeGuest(
            @RequestParam(value = "images", required = false) List<MultipartFile> images,
            @ModelAttribute GuestRequestDTO requestDTO,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        var uploadFileList = filesUtils.uploadFiles(images);
        GuestResponseDTO response = guestService.writeGuestPost(
                requestDTO, 
                userDetails.getMemberInfo().getMemberId(), 
                uploadFileList);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(response, request.getRequestURI()));
    }

    // 2. 게스트 모집글 목록 조회
    @GetMapping("/invite")
    public ResponseEntity<ApiResponse<List<GuestResponseDTO>>> getGuestList(
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String startAge,
            @RequestParam(required = false) String endAge,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String position,
            HttpServletRequest request) {

        List<GuestResponseDTO> guests = guestService.getGuestPostList(region, startAge, endAge, gender, position);
        return ResponseEntity.ok(ApiResponse.success(guests, request.getRequestURI()));
    }

    // 3. 게스트 모집글 상세 조회
    @GetMapping("/invite/post/{NO}")
    public ResponseEntity<ApiResponse<GuestResponseDTO>> getGuest(
            @PathVariable("NO") Long guestRecruitmentPostNo,
            HttpServletRequest request) {

        GuestResponseDTO response = guestService.getGuestPostDetail(guestRecruitmentPostNo);
        return ResponseEntity.ok(ApiResponse.success(response, request.getRequestURI()));
    }

    // 4. 게스트 모집글 수정
    @PutMapping(value = "/{guestRecruitmentPostNo}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<GuestResponseDTO>> updateGuest(
            @PathVariable Long guestRecruitmentPostNo,
            @ModelAttribute GuestRequestDTO requestDTO,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        GuestResponseDTO response = guestService.editGuestPost(
                guestRecruitmentPostNo, 
                requestDTO, 
                userDetails.getMemberInfo().getMemberId());

        return ResponseEntity.ok(ApiResponse.success(response, "게스트 모집글이 수정되었습니다."));
    }

    // 5. 게스트 모집글 삭제
    @DeleteMapping("/{guestRecruitmentPostNo}")
    public ResponseEntity<ApiResponse<Void>> deleteGuest(
            @PathVariable Long guestRecruitmentPostNo,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        guestService.deleteGuestPost(guestRecruitmentPostNo, userDetails.getMemberInfo().getMemberId());
        return ResponseEntity.ok(ApiResponse.success(null, "게스트 모집글이 삭제되었습니다."));
    }
}