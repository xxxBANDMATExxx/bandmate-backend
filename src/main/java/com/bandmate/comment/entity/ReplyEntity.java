package com.bandmate.comment.entity;

import lombok.Data;

@Data
public class ReplyEntity {
	private Long replySn;
	private Long commentSn;
	private Long postNo;
	private Long memberId;
	private Long writerMemberId;
	private String firstRegisterDate;
	private char deleteYesNo;
	private String replyCommentContents;
}
