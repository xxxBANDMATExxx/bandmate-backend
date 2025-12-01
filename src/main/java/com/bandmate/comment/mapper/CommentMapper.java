package com.bandmate.comment.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.bandmate.comment.dto.CommentRequestDTO;
import com.bandmate.comment.dto.CommentResponseDTO;

@Mapper
public interface CommentMapper {
	// 댓글 작성
	int insertComment(CommentRequestDTO requestDTO);
	// 대댓글 작성
	int insertReplyComment(CommentRequestDTO requestDTO);
	// 댓글 조회
	CommentResponseDTO selectCommentById(@Param("commentSn") Long commentSn);
	// 댓글 리스트 조회
	List<CommentResponseDTO> selectCommentsByPostNo(@Param("postNo") Long postNo);
	// 댓글 삭제
	int deleteComment(@Param("commentSn") Long commentSn , @Param("memberId")Long memberId);
	// 대댓글 삭제
	int deleteReply(@Param("replySn") Long replySn, @Param("memberId") Long memberId);
	
}
