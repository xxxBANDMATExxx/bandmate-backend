package com.bandmate.band.dto;

import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BandJoinApplyRequestDTO {
    private Long bandJoinAplySn;       // PK → SN으로 변경
    private Long bandRcrmtPostNo;      // 밴드 모집글 번호 (FK)
    private Long mbrId;                // 회원 ID (FK)
    private String joinSttsCd;         // 가입 상태 코드 (FK)
    private LocalDate bandJoinAplyYmd; // 신청일
    private String bandJoinAplyCn;     // 신청 내용
}
