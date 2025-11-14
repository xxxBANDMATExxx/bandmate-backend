package com.bandmate.studio.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
	 * /api/studios/create
	 */
	@PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ApiResponse<StudioResponseDTO>> createStudio(
			@ModelAttribute StudioRequestDTO requestDTO,
			HttpServletRequest request) {

		StudioResponseDTO responseDTO = studioService.createStudio(requestDTO, false);

		return ResponseEntity.status(201).body(ApiResponse.created(responseDTO, request.getRequestURI()));
	}

	
	/**
	 * 스튜디오 임시저장 조회 Get 
	 * /api/studios/create/temp
	 */
	@GetMapping("/create/temp")
	public ResponseEntity<ApiResponse<StudioResponseDTO>> getTempStudio(
			@RequestParam(required = false, defaultValue = "1") Long mbrId, // 임시
			HttpServletRequest request) {

		// TODO: 나중에 JWT에서 가져오기
		// Long mbrId = jwtService.getCurrentUserId();

		StudioResponseDTO responseDTO = studioService.getTempStudio(mbrId);

		if (responseDTO == null) {
			throw new CustomException(ErrorCode.NOT_FOUND);
		}

		return ResponseEntity.ok(ApiResponse.success(responseDTO, "/studio/create"));
	}

	
	/**
	 * 스튜디오 임시저장 저장 POST 
	 * /api/studios/create/temp
	 */
	@PostMapping(value = "/create/temp", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ApiResponse<StudioResponseDTO>> createTempStudio(
			@ModelAttribute StudioRequestDTO requestDTO,
			HttpServletRequest request) {

		StudioResponseDTO responseDTO = studioService.createStudio(requestDTO, true);

		return ResponseEntity.status(201).body(ApiResponse.created(responseDTO, request.getRequestURI()));
	}

	
	/**
	 * 스튜디오 임시저장 수정 PUT 
	 * - 기존 임시저장을 수정
	 * - complete=true면 임시저장 → 확정 전환
	 */
	@PutMapping("/create/temp")
	public ResponseEntity<ApiResponse<StudioResponseDTO>> editTempStudio(
	        @RequestParam("studioSn") Long studioSn,
	        @RequestParam(value = "complete", defaultValue = "false") boolean complete,
	        @ModelAttribute StudioRequestDTO studioRequestDTO) {
		
	    try {
	        StudioResponseDTO response = studioService.updateTempStudio(studioSn, studioRequestDTO, complete);
	        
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
		@RequestParam(required = false, defaultValue = "1") Long mbrId, // 임시
		 HttpServletRequest request) {
		
	    try {
	        studioService.deleteTempStudio(studioSn);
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
