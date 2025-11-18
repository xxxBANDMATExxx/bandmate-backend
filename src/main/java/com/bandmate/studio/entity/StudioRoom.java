package com.bandmate.studio.entity;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class StudioRoom {

    private Long roomSn;              				// ROOM_ID
    private Long studioSn;            				// STUDIO_SN
    private String roomName;            			// ROOM_NM
    private String roomContent;         			// ROOM_CN
    private BigDecimal area;            			// AREA
    private String roomSeparationCode; 				// ROOM_SE_CODE
    private Integer hourUnitPrice;    				// HR_UNTPRC
    private Integer minimumReservationHourBlock; 	// MIN_RSVT_HR_BLCK
	
}