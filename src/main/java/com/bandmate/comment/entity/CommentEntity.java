package com.bandmate.comment.entity;

import lombok.Data;

@Data
public class CommentEntity {
	private Long commentSn;
	private Long postNo;
	private String memberId;
	private String commentContents;
	private String firstRegisterDate;
	private char deleteYesNo;
}
