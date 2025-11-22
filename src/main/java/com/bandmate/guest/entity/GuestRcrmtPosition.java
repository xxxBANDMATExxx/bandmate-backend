package com.bandmate.guest.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuestRcrmtPosition {
    
    private Integer rcrmtPositionSn;        // 모집 포지션 일련번호 (PK)
    private Long guestRecruitmentPostNo;          // 게스트 모집글 번호 (FK)
    private String positionCd;              // 포지션 코드
    private Integer rcrmtNope;              // 모집 인원수
    
    // 조회 시 추가 필드
    private String positionName;            // 포지션 명칭
}