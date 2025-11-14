package com.bandmate.band.entity;

import java.time.LocalDate;

public class Band {

    private Long bandId;            // PK
    private String bandNm;
    private String areaCd;
    private String sexdstnCd;
    private LocalDate bandFndnYmd;
    private Long rprsFileIdx;
    private LocalDate frstRegYmd;  // 등록일

    public Band() {}

    public Band(String bandNm, String areaCd, String sexdstnCd, LocalDate bandFndnYmd, Long rprsFileIdx) {
        this.bandNm = bandNm;
        this.areaCd = areaCd;
        this.sexdstnCd = sexdstnCd;
        this.bandFndnYmd = bandFndnYmd;
        this.rprsFileIdx = rprsFileIdx;
    }

    // Getter & Setter
    public Long getBandId() { return bandId; }
    public void setBandId(Long bandId) { this.bandId = bandId; }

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

    public LocalDate getFrstRegYmd() { return frstRegYmd; }
    public void setFrstRegYmd(LocalDate frstRegYmd) { this.frstRegYmd = frstRegYmd; }
}
