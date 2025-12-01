package com.bandmate.comment.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.bandmate.comment.dto.CommentRequestDTO;
import com.bandmate.comment.dto.CommentResponseDTO;
import com.bandmate.comment.mapper.CommentMapper;
import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class CommentService {
	private final CommentMapper commentMapper;
	
	//  댓글 작성
	public CommentResponseDTO writeComments(Long postNo,Long memberId,String commentContents,String replyCommentContents, Long parentSn) {
		
		if(parentSn != null) {
			if(!StringUtils.hasLength(replyCommentContents)) {
				throw new CustomException(ErrorCode.INVALID_INPUT_VALUE);
			}
		CommentRequestDTO replyDTO = new CommentRequestDTO();
		replyDTO.setCommentSn(parentSn);
		replyDTO.setMemberId(memberId);
		replyDTO.setReplyCommentContents(replyCommentContents);
		
		int replyRow = commentMapper.insertReplyComment(replyDTO);
		
		if(replyRow != 1 || replyDTO.getCommentSn() == null) {
			throw new CustomException(ErrorCode.DATABASE_ERROR);
		}
			return commentMapper.selectCommentById(parentSn);
		}
		else {
			if(!StringUtils.hasLength(commentContents)) {
				throw new CustomException(ErrorCode.INVALID_INPUT_VALUE);
			}
			CommentRequestDTO parentCommentDTO = new CommentRequestDTO();
			parentCommentDTO.setPostNo(postNo);
			parentCommentDTO.setMemberId(memberId);
			parentCommentDTO.setCommentContents(commentContents);
			
			int parentRow = commentMapper.insertComment(parentCommentDTO);
			
			if(parentRow != 1) {
				throw new CustomException(ErrorCode.DATABASE_ERROR);
			} return commentMapper.selectCommentById(parentCommentDTO.getCommentSn());			
			
		}
	}
	
	// 댓글 삭제
	public void deleteComment(Long commentSn , Long memberId) {
		int updateRows = commentMapper.deleteComment(commentSn, memberId);
		
		if(updateRows < 1) {
			throw new CustomException(ErrorCode.NOT_RESOURCE_OWNER);
		}
	}
	// 대댓글 삭제
	public void deleteReply(Long replySn, Long memberId) {
		int updateRows = commentMapper.deleteReply(replySn, memberId);
		
		if(updateRows < 1) {
			throw new CustomException(ErrorCode.NOT_RESOURCE_OWNER);
		}
	}
	
	// 댓글 조회
	public List<CommentResponseDTO> getCommentsByPostNo(Long postNO){
		return commentMapper.selectCommentsByPostNo(postNO);
	}
}

