package com.bandmate.band.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 모집 포지션 엔티티
 * 테이블명: RCRMTPOSITIONBAND
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RcrmtPosition {

    private Long rcrmtPositionSn;      // PK (AUTO_INCREMENT)
    private String positionCd;          // 포지션 코드 (FK)
    private Long bandRcrmtPostNo;       // 밴드 모집글 번호 (FK)

    // 편의 생성자
    public RcrmtPosition(String positionCd, Long bandRcrmtPostNo) {
        this.positionCd = positionCd;
        this.bandRcrmtPostNo = bandRcrmtPostNo;
    }
}