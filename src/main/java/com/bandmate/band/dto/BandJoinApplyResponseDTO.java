package com.bandmate.band.dto;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BandJoinApplyResponseDTO {
    private Long bandJoinAplySn;    // PK
    private Long bandRcrmtPostNo;   // 밴드 모집글 번호
    private Long mbrId;             // 회원 ID
    private String joinSttsCd;      // 가입 상태 코드
    private LocalDate bandJoinAplyYmd; // 신청일
    private String bandJoinAplyCn;      // 신청 내용
}
