package com.bandmate.comment.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bandmate.comment.dto.CommentReplyDTO;
import com.bandmate.comment.dto.CommentRequestDTO;
import com.bandmate.comment.dto.CommentResponseDTO;
import com.bandmate.comment.mapper.CommentMapper;
import com.bandmate.comment.service.CommentService;
import com.bandmate.common.response.ApiResponse;
import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
import com.bandmate.security.model.CustomUserDetails;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RequestMapping("/api/comment")
@RestController
public class CommentController {
	
	private final CommentService commentService;
	
	// 댓글 작성
	@PostMapping("/{postNo}")
	public ResponseEntity<ApiResponse<CommentResponseDTO>> writeComment(
			@PathVariable(name = "postNo") Long postNo,
			@RequestBody CommentRequestDTO requestDTO,
			@AuthenticationPrincipal CustomUserDetails userDetails,
			HttpServletRequest request){
		
		Long memberId = userDetails.getMemberInfo().getMemberId();
		
		if(memberId == null) {
			throw new CustomException(ErrorCode.USER_NOT_FOUND);
		}
		
		CommentResponseDTO responseDTO = commentService.writeComments(postNo,memberId, requestDTO.getCommentContents(), requestDTO.getReplyCommentContents(), requestDTO.getParentSn());
		
		return ResponseEntity.ok(ApiResponse.success(responseDTO, request.getRequestURI()));
		
	}
	
	// 댓글 삭제
	@DeleteMapping("/{commentSn}")
	public ResponseEntity<ApiResponse<CommentResponseDTO>> deleteComment(
			@PathVariable (name = "commentSn") Long commentSn,
			@AuthenticationPrincipal CustomUserDetails userDetails,
			HttpServletRequest request){
		
		if(userDetails == null) {
			throw new CustomException(ErrorCode.USER_NOT_FOUND);
		}
		Long memberId = userDetails.getMemberInfo().getMemberId();
		
		commentService.deleteComment(commentSn, memberId);
		
		return ResponseEntity.ok(ApiResponse.success(null , request.getRequestURI()));
	}
	
	// 대댓글 삭제
	@DeleteMapping("/reply/{replySn}")
	public ResponseEntity<ApiResponse<CommentReplyDTO>> deleteReply(
			@AuthenticationPrincipal CustomUserDetails userDetails,
			@PathVariable(name = "replySn") Long replySn,
			HttpServletRequest request){
		
		if(userDetails == null) {
			throw new CustomException(ErrorCode.USER_NOT_FOUND);
		}
		Long memberId = userDetails.getMemberInfo().getMemberId();
		
		commentService.deleteReply(replySn , memberId);
		
		return ResponseEntity.ok(ApiResponse.success(null, request.getRequestURI()));
	}
	// 댓글 조회
	@GetMapping("/post/{postNo}")
	public ResponseEntity<ApiResponse<List<CommentResponseDTO>>> getComments(
			HttpServletRequest request,
	        @PathVariable(name = "postNo") Long postNo) {
		
	    List<CommentResponseDTO> comments = commentService.getCommentsByPostNo(postNo);
	    
	    return ResponseEntity.ok(ApiResponse.success(comments, request.getRequestURI()));
	}
}
