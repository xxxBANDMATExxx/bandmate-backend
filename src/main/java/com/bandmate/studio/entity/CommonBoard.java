package com.bandmate.studio.entity;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class CommonBoard {

	private Long postNo;							// POST_NO
	private String postTitle;						// POST_TTL
	private String postContent;						// POST_CN
	private Long writerMemberId;					// WRTR_MBR_ID
	private String boardSeparationCode;				// BBS_SE_CD
	private LocalDateTime firstRegistrationDate;	// FRST_REG_DT
	private Integer InquiryCount;					// INQ_CNT
	private LocalDateTime lastModificationDate;		// LAST_MDFCN_DT
	
}
