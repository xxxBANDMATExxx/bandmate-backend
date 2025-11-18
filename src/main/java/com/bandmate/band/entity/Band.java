package com.bandmate.band.entity;

import java.time.LocalDate;
import java.time.LocalDateTime; // 등록일자 타입 변경
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor // 기본 생성자
public class Band {

    private Long bandId;          // PK
    private String bandNm;
    private String areaCd;
    private String sexdstnCd;
    private LocalDate bandFndnYmd;
    private String rprsFileIdx;
    private LocalDateTime frstRegYmd; // 등록일 (DB timestamp/datetime에 매핑)

    // DTO를 Entity로 변환할 때 사용할 Builder 또는 매개변수 생성자 (선택 사항)
    @Builder
    public Band(String bandNm, String areaCd, String sexdstnCd, 
                LocalDate bandFndnYmd, String rprsFileIdx) {
        this.bandNm = bandNm;
        this.areaCd = areaCd;
        this.sexdstnCd = sexdstnCd;
        this.bandFndnYmd = bandFndnYmd;
        this.rprsFileIdx = rprsFileIdx;
    }
}