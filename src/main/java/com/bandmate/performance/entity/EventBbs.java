package com.bandmate.performance.entity;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.tomcat.jni.FileInfo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventBbs {
    
    // COMTNBBS 테이블
    private Long postNo;
    private String postTtl;
    private String postCn;
    private Long wrtrMbrId;
    private LocalDateTime regDt;
    private LocalDateTime updtDt;
    private String delYn;
    private String bbsSeCd;          // 게시판 구분 코드
    
    // EVENTBBS 테이블
    private Long eventPostNo;
    private String eventPlcAddr;
    private String eventPlcDtlAddr;
    private LocalDateTime eventBgngDt;
    private LocalDateTime eventEndDt;
    private Integer eventFeeAmt;
    private String eventUrl;
    
    // EVENTGENRE 테이블
    private String genreCd;
    private String genreName;        // ✅ 추가: 장르 이름 (COMTNCD.COMTN_CD_NM)
    
    // 첨부파일 목록
    private List<FileInfo> images;
    
    // 작성자 정보 (JOIN 시 추가 가능)
    private String wrtrMbrNickname;
    private String wrtrMbrProfileImg;
    private String wrtrMbrRegion;
}