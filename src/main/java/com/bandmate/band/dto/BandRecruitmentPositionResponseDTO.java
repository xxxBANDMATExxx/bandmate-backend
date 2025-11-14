package com.bandmate.band.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BandRecruitmentPositionResponseDTO {
    private Long rcrmtPositionId;  // PK
    private Long bandRcrmtPostNo;  // 밴드 모집글 번호
    private String positionCd;     // 포지션 코드
}
