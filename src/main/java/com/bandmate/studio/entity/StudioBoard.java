package com.bandmate.studio.entity;

import lombok.Data;

@Data
public class StudioBoard {

	private Long studioBoardSn;				// STUDIO_BBS_SN
	private Long postNo;					// POST_NO
	private Long studioSn;					// STUDIO_SN
	private String reservationBeginningTime;// RSVT_PSBL_BNGN_TM
	private String reservationEndTime;		// RSVT_PSBL_END_TM
	
}
