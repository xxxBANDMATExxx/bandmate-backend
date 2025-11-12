package com.bandmate.band.entity;

import java.time.LocalDate;

public class Band {

    private Long bandId;          // DB PK (auto_increment)
    private String bandNm;        // 밴드 이름
    private String areaCd;        // 지역 코드
    private String sexdstnCd;     // 성별 코드
    private LocalDate bandFndnYmd; // 설립일
    private Long rprsFileId;      // 대표 이미지 파일 ID

    // 기본 생성자
    public Band() {}

    // 전체 필드 생성자 (bandId 포함)
    public Band(Long bandId, String bandNm, String areaCd, String sexdstnCd, LocalDate bandFndnYmd, Long rprsFileId) {
        this.bandId = bandId;
        this.bandNm = bandNm;
        this.areaCd = areaCd;
        this.sexdstnCd = sexdstnCd;
        this.bandFndnYmd = bandFndnYmd;
        this.rprsFileId = rprsFileId;
    }

    // DB insert용 생성자 (bandId 제외)
    public Band(String bandNm, String areaCd, String sexdstnCd, LocalDate bandFndnYmd, Long rprsFileId) {
        this.bandNm = bandNm;
        this.areaCd = areaCd;
        this.sexdstnCd = sexdstnCd;
        this.bandFndnYmd = bandFndnYmd;
        this.rprsFileId = rprsFileId;
    }

    // --- Getter & Setter ---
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

    public Long getRprsFileId() { return rprsFileId; }
    public void setRprsFileId(Long rprsFileId) { this.rprsFileId = rprsFileId; }
}
