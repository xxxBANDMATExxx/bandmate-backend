package com.bandmate.comment.dto;

import lombok.Data;

@Data
public class CommentRequestDTO {
	private Long replySn;
	private Long commentSn;
	private Long parentSn; 
	private Long postNo;
	private Long memberId;
	private Long writerMemberId;
	private String commentContents;
	private String firstRegisterDate;
	private char deleteYesNo;
	private String replyCommentContents;
}
