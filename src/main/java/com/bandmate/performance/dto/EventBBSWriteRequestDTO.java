package com.bandmate.performance.dto;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class EventBBSWriteRequestDTO {

    // COMTNBBS
    private Long postNo; // COMTNBBS PK (MyBatis useGeneratedKeys)
    private String postTtl;
    private String postCn;
    private String wrtrMbrId; // MBR 테이블 이메일(MBR_EML)

    // EVENTBBS
    private Long eventPostNo; // EVENTBBS PK (useGeneratedKeys)
    private String eventPlcAddr;
    private String eventPlcAddrDetail;
    private LocalDateTime eventBgingDt;
    private LocalDateTime eventEndDt;
    private Integer eventFeeAmt;
    private String eventLinkUrl;

    // EVENTGENRE
    private String genreCd;

    // 첨부 파일
    private List<Long> attachedFileIds;
}
