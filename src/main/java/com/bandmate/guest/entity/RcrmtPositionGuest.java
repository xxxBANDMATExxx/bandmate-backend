package com.bandmate.guest.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RcrmtPositionGuest {
    
    private Long rcrmtPositionSn;           // 모집 포지션 일련번호 (PK)
    private String positionCd;              // 포지션 코드 (FK → COMTNCD)
    private Long guestAplyId;               // 게스트 신청 ID (FK)
    private Integer rcrmtNope;              // 모집인원
    
    // 조회 시 추가 필드
    private String positionName;            // 포지션 명칭 (COMTNCD)
}