package com.bandmate.studio.controller;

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

import com.bandmate.common.response.ApiResponse;
import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
import com.bandmate.security.model.CustomUserDetails;
import com.bandmate.studio.dto.StudioRequestDTO;
import com.bandmate.studio.dto.StudioResponseDTO;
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
	    
	    if (responseDTO == null) {
	        throw new CustomException(ErrorCode.NOT_FOUND);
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
	
	
	
}