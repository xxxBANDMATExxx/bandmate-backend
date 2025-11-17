package com.bandmate.studio.entity;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ReservationTimeDetail {
    
    private Long reservationTimeDetailId;        	// RSVT_TM_DTL_ID
    private Long reservationSn;                  	// RSVT_SN
    private LocalDateTime reservationBeginningTime;	// RSVT_BGNG_TM
    private LocalDateTime reservationEndTime;      	// RSVT_END_TM
    
}