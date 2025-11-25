package com.bandmate.studio.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bandmate.common.response.ApiResponse;
import com.bandmate.security.model.CustomUserDetails;
import com.bandmate.studio.dto.StudioPostCreateRequestDTO;
import com.bandmate.studio.dto.StudioResponseDTO;
import com.bandmate.studio.service.StudioPostService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/studio/post")
public class StudioPostController {
	
	private final StudioPostService studioPostService;
	
	/**
	 * 스튜디오 게시글 생성 POST 
	 */
	@PostMapping(value = "/")
	public ResponseEntity<ApiResponse<Long>> writeStudioPost(
			@ModelAttribute StudioPostCreateRequestDTO requestDTO,
			@AuthenticationPrincipal CustomUserDetails userDetails,
			HttpServletRequest request) {

		Long memberId = userDetails.getMemberInfo().getMemberId();
		Long postNo = studioPostService.writeStudioPost(requestDTO, memberId);

		return ResponseEntity.status(201).body(ApiResponse.created(postNo, request.getRequestURI()));
	}
}
