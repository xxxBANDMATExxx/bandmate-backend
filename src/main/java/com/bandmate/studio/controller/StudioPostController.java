package com.bandmate.studio.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bandmate.common.response.ApiResponse;
import com.bandmate.security.model.CustomUserDetails;
import com.bandmate.studio.dto.studioPost.StudioPostCreateRequestDTO;
import com.bandmate.studio.dto.studioPost.StudioPostResponseDTO;
import com.bandmate.studio.dto.studioPost.StudioPostsRequestDTO;
import com.bandmate.studio.dto.studioPost.StudioPostsResponseDTO;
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
	@PostMapping({"/", ""})
	public ResponseEntity<ApiResponse<Long>> writeStudioPost(
			@RequestBody StudioPostCreateRequestDTO requestDTO,
			@AuthenticationPrincipal CustomUserDetails userDetails,
			HttpServletRequest request) {

		Long memberId = userDetails.getMemberInfo().getMemberId();
		Long postNo = studioPostService.writeStudioPost(requestDTO, memberId);

		return ResponseEntity.status(201).body(ApiResponse.created(postNo, request.getRequestURI()));
	}
	
	/**
	 * 스튜디오 게시글 목록 조회
	 */
	@GetMapping("/list")
	public ResponseEntity<ApiResponse<List<StudioPostsResponseDTO>>> getStudioPosts(
			StudioPostsRequestDTO requestDTO,
	        HttpServletRequest request) {
	    
	    List<StudioPostsResponseDTO> responseDTO = studioPostService.getStudioPosts(requestDTO);
	    
	    return ResponseEntity.ok(ApiResponse.success(responseDTO, request.getRequestURI()));
	}
	
	/**
	 * 스튜디오 게시글 상세 조회
	 */
	@GetMapping("/{postNo}")
	public ResponseEntity<ApiResponse<StudioPostResponseDTO>> getStudioPostDetail(
	        @PathVariable Long postNo,
	        HttpServletRequest request) {
	    
	    try {
	        StudioPostResponseDTO responseDTO = studioPostService.getStudioPostDetail(postNo);
	        
	        return ResponseEntity.ok(
	            ApiResponse.success(responseDTO, request.getRequestURI())
	        );
	        
	    } catch (IllegalArgumentException e) {
	        // 존재하지 않는 게시글
	        return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                .body(ApiResponse.error(404, e.getMessage(), request.getRequestURI()));
	                
	    } catch (Exception e) {
	        // 기타 예외
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body(ApiResponse.error(500, "게시글 조회 중 오류가 발생했습니다.", request.getRequestURI()));
	    }
	}
	
}
