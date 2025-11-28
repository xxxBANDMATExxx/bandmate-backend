package com.bandmate.studio.entity;

import java.sql.Timestamp;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class Settlement {

    private Long stlmSn;
    private Long rsvtSn;
    private String ordrId;
    private String paymentKey;
    private String transactionId;
    private Integer settlementAmount;
    private String settlementMethodCode;
    private String settlementStatusCode;
    private LocalDateTime approvalDate;
    private LocalDateTime returnCancelRefundDate;
    private Timestamp firstRegistrationYmd;
    
}