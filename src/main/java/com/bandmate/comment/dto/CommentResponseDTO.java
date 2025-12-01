package com.bandmate.comment.dto;

import java.util.List;

import lombok.Data;

@Data
public class CommentResponseDTO {
	private Long commentSn;
	private Long postNo;
	private Long memberId;
	private String memberNickname;
	private String commentContents;
	private String firstRegisterDate;
	private char deleteYesNo;
	private List<CommentReplyDTO> replies;
}