package com.bandmate.performance.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import java.time.LocalDateTime;

/**
 * EVENTBBS (공연 안내글) 테이블과 매핑되는 Entity (MyBatis용)
 */
@Getter
@Setter
@ToString
public class EventBbs {
    private Long eventPostNo;       // EVENT_POST_NO (PK)
    private String eventPlcAddr;    // EVENT_PLC_ADDR (공연장 주소)
    private String eventPlcDtlAddr; // EVENT_PLC_DTL_ADDR (공연장 상세 주소)
    private Long eventFeeAmt;       // EVENT_FEE_AMT (공연 입장료)
    private String eventLinkUrl;    // EVENT_LINK_URL (공연 링크 URL)
    private Long postNo;            // POST_NO (COMTNBBS의 FK)
    private LocalDateTime eventBgingDt; // EVENT_BGING_DT (공연 시작 일시)
    private LocalDateTime eventEndDt;   // EVENT_END_DT (공연 종료 일시)
}