package com.bandmate.studio.entity;

import java.sql.Time;

import lombok.Data;

@Data
public class Studio {
	
    private Long studioSn;            		// STUDIO_SN
    private Long mbrId;	            		// MBR_ID
    private String studioName;          	// STUDIO_NM
    private String studioBeginningTime;       // STUDIO_BGNG_TM
    private String studioEndTime;         	// STUDIO_END_TM
    private String studioTelephoneNumber; 	// STUDIO_TELNO
    private String studioAddress;       	// STUDIO_ADDR
    private String studioDetailAddress; 	// STUDIO_DTL_ADDR
    private String studioStatusCode;    	// STUDIO_STTS_CD
    private String regionCode;    			// REGION_CD
    
}