package com.bandmate.band.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BandRecruitmentPositionRequestDTO {
    private Long bandRcrmtPostNo; // 밴드 모집글 번호 (FK)
    private String positionCd;    // 모집 포지션 코드 (FK)
    private Long rcrmtPositionId; 
}
