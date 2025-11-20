package com.bandmate.band.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

/**
 * 밴드 장르 엔티티
 * 장르
 * 테이블명: BANDGENRE
 */
@Getter
@Setter
@NoArgsConstructor
public class BandGenre {

    // 밴드-장르 고유 번호 (PK, AUTO_INCREMENT)
    private Long bandGenreSn;

    // 밴드 ID (FK)
    private Long bandId;

    // 장르 코드 (FK)
    private String genreCd;

    /**
     * 생성자
     */
    public BandGenre(Long bandId, String genreCd) {
        this.bandId = bandId;
        this.genreCd = genreCd;
    }
}