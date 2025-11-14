package com.bandmate.studio.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bandmate.common.response.ApiResponse;
import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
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
			@ModelAttribute StudioRequestDTO requestDTO,
			@AuthenticationPrincipal UserDetails userDetails,
			HttpServletRequest request) {

		Long mbrId = Long.parseLong(userDetails.getUsername());
		StudioResponseDTO responseDTO = studioService.createStudio(requestDTO, mbrId, false);

		return ResponseEntity.status(201).body(ApiResponse.created(responseDTO, request.getRequestURI()));
	}

	/**
	 * 스튜디오 임시저장 조회 Get
	 */
	@GetMapping("/create/temp")
	public ResponseEntity<ApiResponse<StudioResponseDTO>> getTempStudio(
			@AuthenticationPrincipal UserDetails userDetails,  // ⭐ JWT 추가
			HttpServletRequest request) {

		Long mbrId = Long.parseLong(userDetails.getUsername());  // ⭐ JWT에서 추출
		StudioResponseDTO responseDTO = studioService.getTempStudio(mbrId);

		if (responseDTO == null) {
			throw new CustomException(ErrorCode.NOT_FOUND);
		}

		return ResponseEntity.ok(ApiResponse.success(responseDTO, "/studio/create"));
	}

	/**
	 * 스튜디오 임시저장 저장 POST
	 */
	@PostMapping(value = "/create/temp", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ApiResponse<StudioResponseDTO>> createTempStudio(
			@ModelAttribute StudioRequestDTO requestDTO,
			@AuthenticationPrincipal UserDetails userDetails,  // ⭐ JWT 추가
			HttpServletRequest request) {

		Long mbrId = Long.parseLong(userDetails.getUsername());  // ⭐ JWT에서 추출
		StudioResponseDTO responseDTO = studioService.createStudio(requestDTO, mbrId, true);

		return ResponseEntity.status(201).body(ApiResponse.created(responseDTO, request.getRequestURI()));
	}

	/**
	 * 스튜디오 임시저장 수정 PUT
	 */
	@PutMapping("/create/temp")
	public ResponseEntity<ApiResponse<StudioResponseDTO>> editTempStudio(
	        @RequestParam("studioSn") Long studioSn,
	        @RequestParam(value = "complete", defaultValue = "false") boolean complete,
	        @ModelAttribute StudioRequestDTO studioRequestDTO,
	        @AuthenticationPrincipal UserDetails userDetails) {  // ⭐ JWT 추가
		
	    try {
	        Long mbrId = Long.parseLong(userDetails.getUsername());  // ⭐ JWT에서 추출
	        StudioResponseDTO response = studioService.updateTempStudio(studioSn, studioRequestDTO, mbrId, complete);
	        
	        String message = complete ? "스튜디오가 등록되었습니다." : "임시저장이 수정되었습니다.";
	        return ResponseEntity.ok(ApiResponse.success(response, message));
	        
	    } catch (IllegalArgumentException | IllegalStateException e) {
	        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
	                .body(ApiResponse.error(400, e.getMessage(), "/api/studio/create/temp"));
	    } catch (Exception e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body(ApiResponse.error(500, "임시저장 수정 실패: " + e.getMessage(), "/api/studio/create/temp"));
	    }	
	}
	
	/**
	 * 임시저장 삭제
	 */
	@DeleteMapping("/create/temp")
	public ResponseEntity<ApiResponse<Void>> deleteTempStudio(
        @RequestParam("studioSn") Long studioSn,
        @AuthenticationPrincipal UserDetails userDetails) {  // ⭐ JWT 추가
		
	    try {
	        Long mbrId = Long.parseLong(userDetails.getUsername());  // ⭐ JWT에서 추출
	        studioService.deleteTempStudio(studioSn, mbrId);
	        return ResponseEntity.ok(ApiResponse.success(null, "임시저장이 삭제되었습니다."));
	        
	    } catch (IllegalArgumentException | IllegalStateException e) {
	        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
	                .body(ApiResponse.error(400, e.getMessage(), "/api/studio/create/temp"));
	    } catch (Exception e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body(ApiResponse.error(500, "임시저장 삭제 실패: " + e.getMessage(), "/api/studio/create/temp"));
	    }
	}	
}