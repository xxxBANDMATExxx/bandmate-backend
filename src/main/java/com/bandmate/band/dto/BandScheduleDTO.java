package com.bandmate.band.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 밴드 일정 응답 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BandScheduleDTO {
    
    // DB 컬럼과 매핑
    private Long bandSchdlSn;        // 일정 ID (BAND_SCHDL_SN)
    private Long bandId;             // 밴드 ID (BAND_ID)
    private String schdlNm;          // 일정 제목 (SCHDL_NM)
    private String schdlCn;          // 일정 내용 (SCHDL_CN)
    private String schdlYmd;         // 일정 시작 날짜 (SCHDL_YMD) - YYYY-MM-DD
    private String schdlEndYmd;      // 일정 종료 날짜 (SCHDL_YMD) - YYYY-MM-DD
    private String schdlBgngTm;      // 시작 시간 (SCHDL_BGNG_TM) - HH:mm
    private String schdlEndTm;       // 종료 시간 (SCHDL_END_TM) - HH:mm
    private String colorCd;  
    
    // 프론트엔드 호환용 (기존 필드명 유지 - deprecated)
    @Deprecated
    public Long getBandSchdlId() {
        return bandSchdlSn;
    }
    
    @Deprecated
    public void setBandSchdlId(Long bandSchdlId) {
        this.bandSchdlSn = bandSchdlId;
    }
    
    @Deprecated
    public String getBandSchdlTtl() {
        return schdlNm;
    }
    
    @Deprecated
    public void setBandSchdlTtl(String bandSchdlTtl) {
        this.schdlNm = bandSchdlTtl;
    }
    
    @Deprecated
    public String getBandSchdlCn() {
        return schdlCn;
    }
    
    @Deprecated
    public void setBandSchdlCn(String bandSchdlCn) {
        this.schdlCn = bandSchdlCn;
    }
}