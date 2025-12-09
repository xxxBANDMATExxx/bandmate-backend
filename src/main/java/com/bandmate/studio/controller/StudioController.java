package com.bandmate.studio.controller;

import java.util.List;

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

import com.bandmate.common.response.ApiResponse;
import com.bandmate.security.model.CustomUserDetails;
import com.bandmate.studio.dto.studio.RoomResponseDTO;
import com.bandmate.studio.dto.studio.StudioRequestDTO;
import com.bandmate.studio.dto.studio.StudioResponseDTO;
import com.bandmate.studio.service.StudioService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/studio")
public class StudioController {

	private final StudioService studioService;

	/**
	 * 스튜디오 생성 POST 
	 */
	@PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ApiResponse<StudioResponseDTO>> createStudio(
			@RequestParam(value = "isTemp", defaultValue = "true") boolean isTemp,
			@ModelAttribute StudioRequestDTO requestDTO,
			@AuthenticationPrincipal CustomUserDetails userDetails,
			HttpServletRequest request) {

		Long memberId = userDetails.getMemberInfo().getMemberId();
		StudioResponseDTO responseDTO = studioService.createStudio(requestDTO, memberId, isTemp);

		return ResponseEntity.status(201).body(ApiResponse.created(responseDTO, request.getRequestURI()));
	}
	
	/**
	 * 임시저장 조회
	 */
	@GetMapping("/temp")
	public ResponseEntity<ApiResponse<StudioResponseDTO>> getTempStudio(
	        @AuthenticationPrincipal CustomUserDetails userDetails,
	        HttpServletRequest request) {

	    Long memberId = userDetails.getMemberInfo().getMemberId();
	    StudioResponseDTO responseDTO = studioService.getTempStudio(memberId);

	    // ✅ 임시저장 없을 때 204 No Content 또는 빈 응답 반환
	    if (responseDTO == null) {
	        return ResponseEntity
	                .status(204)  // 204 No Content
	                .body(ApiResponse.success(null, "임시저장된 데이터가 없습니다."));
	    }

	    return ResponseEntity.ok(ApiResponse.success(responseDTO, request.getRequestURI()));
	}
	
	/**
	 * 스튜디오 삭제 (임시저장/확정 모두)
	 */
	@DeleteMapping("/{studioSn}")
	public ResponseEntity<ApiResponse<Void>> deleteStudio(
	        @PathVariable Long studioSn,
	        @AuthenticationPrincipal CustomUserDetails userDetails,
	        HttpServletRequest request) {
	    
	    Long memberId = userDetails.getMemberInfo().getMemberId();
	    studioService.deleteStudio(studioSn, memberId);
	    
	    return ResponseEntity.ok(ApiResponse.success(null, "스튜디오가 삭제되었습니다."));
	}
	
	/**
	 * 내 스튜디오 조회(목록)
	 */
	@GetMapping("/me")
	public ResponseEntity<ApiResponse<List<StudioResponseDTO>>> getMyStudios(
	        @AuthenticationPrincipal CustomUserDetails userDetails,
	        HttpServletRequest request) {
	    
	    Long memberId = userDetails.getMemberInfo().getMemberId();
	    List<StudioResponseDTO> responseDTO = studioService.getMyStudios(memberId);
	    
	    return ResponseEntity.ok(ApiResponse.success(responseDTO, request.getRequestURI()));
	}
	
	/**
	 * 스튜디오 상세 조회
	 */
	@GetMapping("/{studioSn}")
	public ResponseEntity<ApiResponse<StudioResponseDTO>> getStudio(
	        @PathVariable Long studioSn,
	        @AuthenticationPrincipal CustomUserDetails userDetails,
	        HttpServletRequest request) {
	    
	    Long memberId = userDetails.getMemberInfo().getMemberId();
	    StudioResponseDTO responseDTO = studioService.getStudioById(studioSn, memberId);
	    
	    return ResponseEntity.ok(ApiResponse.success(responseDTO, request.getRequestURI()));
	}

	/**
	 * 스튜디오 수정 (임시저장 수정/확정, 확정 수정)
	 */
	@PutMapping("/{studioSn}")
	public ResponseEntity<ApiResponse<StudioResponseDTO>> editStudio(
	        @PathVariable Long studioSn,
	        @RequestParam(value = "isTemp", defaultValue = "false") boolean isTemp,
	        @ModelAttribute StudioRequestDTO requestDTO,
	        @AuthenticationPrincipal CustomUserDetails userDetails,
	        HttpServletRequest request) {
	    
	    Long memberId = userDetails.getMemberInfo().getMemberId();
	    StudioResponseDTO responseDTO = studioService.editStudio(studioSn, requestDTO, memberId, isTemp);
	    
	    String message = isTemp ? "임시저장이 수정되었습니다." : "스튜디오가 수정되었습니다.";
	    return ResponseEntity.ok(ApiResponse.success(responseDTO, message));
	}
	
	/**
	 * 단일 방 정보 조회
	 */
	@GetMapping("/room/{roomSn}")
	public ResponseEntity<ApiResponse<RoomResponseDTO>> getRoom(
	        @PathVariable Long roomSn,
	        HttpServletRequest request) {
	    
		RoomResponseDTO responseDTO = studioService.getRoomById(roomSn);
	    
	    return ResponseEntity.ok(ApiResponse.success(responseDTO, request.getRequestURI()));
	}
	
}