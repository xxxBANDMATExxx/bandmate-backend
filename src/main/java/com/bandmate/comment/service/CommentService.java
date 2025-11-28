package com.bandmate.comment.service;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.bandmate.comment.dto.CommentRequestDTO;
import com.bandmate.comment.dto.CommentResponseDTO;
import com.bandmate.comment.mapper.CommentMapper;
import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CommentService {
	private final CommentMapper commentMapper;
	
	public CommentResponseDTO writeComments(Long postNo,Long memberId,String commentContents,String replyCommentContents) {
		if(!StringUtils.hasLength(commentContents)) {
			throw new CustomException(ErrorCode.INVALID_INPUT_VALUE);
		}
		CommentRequestDTO parentCommentDTO = new CommentRequestDTO();
		parentCommentDTO.setMemberId(memberId);
		parentCommentDTO.setPostNo(postNo);
		parentCommentDTO.setCommentContents(commentContents);
		
		int parentRow = commentMapper.insertComment(parentCommentDTO);
		if(parentRow != 1 || parentCommentDTO.getCommentSn() == null) {
			throw new CustomException(ErrorCode.DATABASE_ERROR);
		}		
		
		Long commentSn = parentCommentDTO.getCommentSn();
		
		if(StringUtils.hasLength(replyCommentContents)) {
			CommentRequestDTO replyComentDTO = new CommentRequestDTO();
			replyComentDTO.setCommentSn(commentSn);
			replyComentDTO.setMemberId(memberId);
			replyComentDTO.setReplyCommentContents(replyCommentContents);
			
			int replyRow = commentMapper.insertReplyComment(replyComentDTO);
			if(replyRow != 1) {
				System.err.println("경고 : 상위 댓글에 댓글 다는것이 금지 상위 SN: " + commentSn );
			}
		}
			
			CommentResponseDTO responseDTO = commentMapper.selectCommentById(commentSn);
			if(responseDTO == null) {
				throw new CustomException(ErrorCode.COMMENT_NOT_FOUND);
			} return responseDTO;
		}
	public void deleteComment(Long commentSn , Long memberId) {
		int updateRows = commentMapper.deleteComment(commentSn, memberId);
		
		if(updateRows < 1) {
			throw new CustomException(ErrorCode.NOT_RESOURCE_OWNER);
		}
	}

	public void deleteReply(Long replySn, Long memberId) {
		int updateRows = commentMapper.deleteReply(replySn, memberId);
		
		if(updateRows < 1) {
			throw new CustomException(ErrorCode.NOT_RESOURCE_OWNER);
		}
	}
}

