package com.bandmate.band.dto;

import java.time.LocalDate;

public class BandRequestDTO {

    private String bandNm;          // 밴드 이름
    private String areaCd;          // 지역 코드
    private String sexdstnCd;       // 성별 코드
    private LocalDate bandFndnYmd;  // 설립일
    private Long rprsFileIdx;       // 대표 이미지 파일 ID (선택)

    public BandRequestDTO() {}

    public BandRequestDTO(String bandNm, String areaCd, String sexdstnCd, LocalDate bandFndnYmd, Long rprsFileIdx) {
        this.bandNm = bandNm;
        this.areaCd = areaCd;
        this.sexdstnCd = sexdstnCd;
        this.bandFndnYmd = bandFndnYmd;
        this.rprsFileIdx = rprsFileIdx;
    }

    public String getBandNm() { return bandNm; }
    public void setBandNm(String bandNm) { this.bandNm = bandNm; }

    public String getAreaCd() { return areaCd; }
    public void setAreaCd(String areaCd) { this.areaCd = areaCd; }

    public String getSexdstnCd() { return sexdstnCd; }
    public void setSexdstnCd(String sexdstnCd) { this.sexdstnCd = sexdstnCd; }

    public LocalDate getBandFndnYmd() { return bandFndnYmd; }
    public void setBandFndnYmd(LocalDate bandFndnYmd) { this.bandFndnYmd = bandFndnYmd; }

    public Long getRprsFileIdx() { return rprsFileIdx; }
    public void setRprsFileIdx(Long rprsFileIdx) { this.rprsFileIdx = rprsFileIdx; }
}
