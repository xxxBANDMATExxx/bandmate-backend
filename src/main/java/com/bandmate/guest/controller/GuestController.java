package com.bandmate.guest.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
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

   
    @PostMapping(value = "/write", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<GuestResponseDTO>> writeGuest(
            @RequestParam(value = "images", required = false) List<MultipartFile> images, // List<MultipartFile>
            @ModelAttribute GuestRequestDTO requestDTO,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        Long mbrId = userDetails.getMemberInfo().getMemberId();
        
        GuestResponseDTO response = guestService.writeGuestPost(requestDTO,mbrId,images);
        
        return ResponseEntity.ok(ApiResponse.success(response, request.getRequestURI()));
    }

    // 2. 게스트 모집글 목록 조회
    @GetMapping("/list")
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
    @GetMapping("/list/post/{NO}")
    public ResponseEntity<ApiResponse<GuestResponseDTO>> getGuest(
            @PathVariable("NO") Long guestRecruitmentPostNo,
            HttpServletRequest request) {

        GuestResponseDTO response = guestService.getGuestPostDetail(guestRecruitmentPostNo);
        return ResponseEntity.ok(ApiResponse.success(response, request.getRequestURI()));
    }
    
 // 4. 게스트 모집글 수정
    @PutMapping(value = "/edit/{guestRecruitmentPostNo}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<GuestResponseDTO>> updateGuest(
            @PathVariable Long guestRecruitmentPostNo,
            @RequestParam(value = "images", required = false) List<MultipartFile> images, // 파일 목록
            @ModelAttribute GuestRequestDTO requestDTO,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest httpRequest) {
        try {
            Long memberId = userDetails.getMemberInfo().getMemberId();
            // 수정된 코드에서 불필요한 주석을 제거했습니다.
            GuestResponseDTO response = guestService.editGuestPost(
                    guestRecruitmentPostNo, requestDTO, memberId, images
            );
            return ResponseEntity.ok(ApiResponse.success(response, "신청이 수정되었습니다."));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, e.getMessage(), httpRequest.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "수정 실패: " + e.getMessage(), httpRequest.getRequestURI()));
        }
    }

    
	/*
	 *     @PutMapping(value = "/edit/{guestRecruitmentPostNo}")     public
	 * ResponseEntity<ApiResponse<GuestResponseDTO>> updateGuest(          
	 *   @PathVariable Long guestRecruitmentPostNo,             @RequestParam(value
	 * = "images", required = false) List<MultipartFile> images, // 파일 목록          
	 *   @ModelAttribute GuestRequestDTO requestDTO,          
	 *   @AuthenticationPrincipal CustomUserDetails userDetails) {
	 * 
	 *                 // Service 호출 시, 파일 목록(images)을 함께 전달합니다.        
	 * GuestResponseDTO response = guestService.editGuestPost(                
	 * guestRecruitmentPostNo,                 requestDTO,                 memberId,
	 *                 images // List<MultipartFile> 전달 );
	 * 
	 *         return ResponseEntity.ok(ApiResponse.success(response,
	 * "게스트 모집글이 수정되었습니다."));     }
	 */

    // 5. 게스트 모집글 삭제
    @DeleteMapping("/{guestRecruitmentPostNo}")
    public ResponseEntity<ApiResponse<Void>> deleteGuest(
            @PathVariable Long guestRecruitmentPostNo,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        guestService.deleteGuestPost(guestRecruitmentPostNo, userDetails.getMemberInfo().getMemberId());
        return ResponseEntity.ok(ApiResponse.success(null, "게스트 모집글이 삭제되었습니다."));
    }
    
    // 6. 게스트 모집완료 처리 (수정된 부분)
    @PutMapping("/{guestRecruitmentPostNo}/complete")
    public ResponseEntity<ApiResponse<Void>> completeRecruitment(
            @PathVariable Long guestRecruitmentPostNo,
            HttpServletRequest request) {
        try {
            guestService.completeRecruitment(guestRecruitmentPostNo);
            
            // 기존 deleteGuest 등과 동일하게 ApiResponse.success 사용 (데이터는 null, 메시지는 "모집이 완료되었습니다.")
            return ResponseEntity.ok(ApiResponse.success(null, "모집이 완료되었습니다."));
            
        } catch (Exception e) {
            log.error("모집 완료 처리 중 오류 발생", e);
            // 에러 발생 시 기존 updateGuest 등과 동일한 포맷으로 에러 응답
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "모집 완료 처리 중 오류가 발생했습니다.", request.getRequestURI()));
        }
    }
    
    
}