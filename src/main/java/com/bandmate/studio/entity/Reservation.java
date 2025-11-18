package com.bandmate.studio.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class Reservation {
    
    private Long reservationSn;              // RSVT_SN
    private String orderId;                  // ORDR_ID
    private Long roomSn;                     // ROOM_SN
    private Long memberId;                   // MBR_ID
    private LocalDate reservationDate;       // RSVT_YMD
    private Integer totalAmount;             // TOT_AMT
    private String reservationStatusCode;    // RSVT_STTS_CD
    private Long cancelMemberId;             // RTRCN_MBR_ID
    private LocalDateTime cancelDateTime;    // RTRCN_DT
    private String cancelReason;             // RTRCN_RSN
    private LocalDateTime createdDateTime;   // FRST_REG_YMD
    
}