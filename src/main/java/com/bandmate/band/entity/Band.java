package com.bandmate.band.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 밴드 엔티티
 * 테이블명: BAND
 */
@Getter
@Setter
@NoArgsConstructor
public class Band {
    // 밴드 ID (PK, AUTO_INCREMENT)
    private Long bandId;
    
    // 밴드명
    private String bandNm;
    
    // 지역 코드
    private String areaCd;
    
    // 성별 코드
    private String sexdstnCd;
    
    // 밴드 결성일
    private LocalDate bandFndnYmd;
    
    // 대표 파일 ID
    private String rprsFileIdx;
    private String rprsFilePath;
    
    // 등록일시
    private LocalDateTime frstRegYmd;
    
    // 조회용 추가 필드
    private Integer memberCount;
    private String areaName;        // 지역명 (변환)
    private String genderName;      // 성별명 (변환)
    private Boolean isMaster;       // 현재 사용자가 마스터인지 여부
    
    /**
     * Builder 패턴 생성자
     */
    @Builder
    public Band(Long bandId,String bandNm, String areaCd, String sexdstnCd, 
                LocalDate bandFndnYmd, String rprsFileIdx) {
    	this.bandId = bandId;
        this.bandNm = bandNm;
        this.areaCd = areaCd;
        this.sexdstnCd = sexdstnCd;
        this.bandFndnYmd = bandFndnYmd;
        this.rprsFileIdx = rprsFileIdx;
    }
    
    /**
     * 밴드원 확인
     */
    private Boolean isMember;
}