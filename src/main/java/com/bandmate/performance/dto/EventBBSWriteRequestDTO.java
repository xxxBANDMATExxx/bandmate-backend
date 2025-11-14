package com.bandmate.performance.dto;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class EventBBSWriteRequestDTO {

    // COMTNBBS
    private Long postNo;
    private String postTtl;     // 게시글 제목
    private String postCn;      // 게시글 내용
    private Long wrtrMbrId;     // 회원 PK
    private String bbsSeCd;     // 기존 COMTNCD 코드 사용

    // EVENTBBS
    private Long eventPostNo;
    private String eventPlcAddr;
    private String eventPlcAddrDetail;
    private LocalDateTime eventBgngDt;
    private LocalDateTime eventEndDt;
    private Integer eventFeeAmt;
    private String eventLinkUrl;

    // EVENTGENRE
    private String genreCd;
}
