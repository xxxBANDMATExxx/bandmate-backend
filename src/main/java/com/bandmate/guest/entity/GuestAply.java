package com.bandmate.guest.entity;


import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuestAply {
    
    private Long guestAplyId;               // 게스트 신청 ID (PK)
    private Long guestRecruitmentPostNo;          // 게스트 모집글 번호 (FK)
    private Long mbrId;                     // 신청자 회원 ID (FK)
    private String joinSttsCd;              // 참여 상태 코드 (pending/accepted/rejected)
    private String guestAplyCn;             // 신청 내용
    
    private LocalDate guestAplyYmd;        // 신청 등록일
    
    // 조회 시 추가 필드
    private String applicantNickname;       // 신청자 닉네임
    private String applicantProfileImg;     // 신청자 프로필
    private Integer applicantAge;           // 신청자 나이
    private String applicantGender;         // 신청자 성별
    private String applicantLocation;       // 신청자 지역
    private String appliedPositions;        // 신청 포지션들 (쉼표 구분)
    private List<RcrmtPositionGuest> appliedDetails;
}