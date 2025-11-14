package com.bandmate.studio.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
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

}
