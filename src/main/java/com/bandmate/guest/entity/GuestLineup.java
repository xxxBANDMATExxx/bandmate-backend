package com.bandmate.guest.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuestLineup {
    
    private Long guestLineupSn;          // 게스트 라인업 일련번호 (PK)
    private Long guestRecruitmentPostNo;          // 게스트 모집글 번호 (FK)
    private Long mbrId;                     // 회원 ID (FK)
    private String cfmPositionCd;           // 확정 포지션 코드
    
    // 조회 시 추가 필드
    private String memberNickname;          // 멤버 닉네임
    private String memberProfileImg;        // 멤버 프로필
    private String positionName;            // 포지션 명칭
    private Boolean isGuest;                // 게스트 여부 (true)
}