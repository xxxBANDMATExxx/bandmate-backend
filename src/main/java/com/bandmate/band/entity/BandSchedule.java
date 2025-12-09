package com.bandmate.band.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 밴드 일정 엔티티 (DB 컬럼 매핑)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BandSchedule {

    private Long bandSchdlSn;    // 일정 ID (BAND_SCHDL_SN)
    private Long bandId;         // 밴드 ID (BAND_ID)
    private String schdlNm;      // 일정 제목 (SCHDL_NM)
    private String schdlCn;      // 일정 내용 (SCHDL_CN)
    private String schdlYmd;     // 일정 시작 날짜 (SCHDL_YMD) - YYYY-MM-DD
    private String schdlEndYmd;     // 일정 종료 날짜 (SCHDL_YMD) - YYYY-MM-DD
    private String schdlBgngTm;  // 시작 시간 (SCHDL_BGNG_TM) - HH:mm
    private String schdlEndTm;   // 종료 시간 (SCHDL_END_TM) - HH:mm
    private String colorCd;  

}
