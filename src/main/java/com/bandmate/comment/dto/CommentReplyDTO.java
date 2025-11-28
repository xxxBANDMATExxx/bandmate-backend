package com.bandmate.comment.dto;

import lombok.Data;

@Data
public class CommentReplyDTO {
	private Long replySn;
	private Long parentSn; 
	private Long memberId; 
	private String replyContents;
	private String firstRegisterDate;
	private char deleteYesNo;
}
