package com.bandmate.studio.dto.studioPost;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class StudioPostsResponseDTO {
	
    private Long postNo;           					// POST_NO
    private String postTitle;      					// POST_TTL
    private String nickname;   						// NKNM
    private String boardSeparationCode; 			// BBS_SE_CD
    private String boardSeparationName; 			// COMTN_CD_NM
    private LocalDateTime firstRegistrationDate;    // FRST_REG_DT
    private Long studioSn;         					// STUDIO_SN
    private String regionCode;     					// REGION_CD
    private String regionName;     					// COMTN_CD_NM
    
}
