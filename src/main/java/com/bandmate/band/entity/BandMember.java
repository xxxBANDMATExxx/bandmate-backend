package com.bandmate.band.entity;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

/**
 * 밴드 멤버 엔티티
 * 테이블명: BANDMBR
 */
@Getter
@Setter
@NoArgsConstructor
public class BandMember {
    // 밴드-회원 고유 번호 (PK, AUTO_INCREMENT)
    private Long bandMbrSn;
    
    // 밴드 ID (FK)
    private Long bandId;
    
    // 회원 ID (FK)
    private Long mbrId;
    
    // 밴드 직책 코드 (예: band_jbttl_cd_01)
    private String bandJbttlCd;
    
    // 가입 상태 코드 (예: join_stts_cd_05)
    private String joinSttsCd;
    
    // 가입일
    private LocalDate joinYmd;
    
    // 탈퇴일
    private LocalDate whdwlYmd;
    
    // 조회용 추가 필드 (JOIN 결과)
    private String memberNickname;       // 멤버 닉네임
    private String memberProfileImage;   // 멤버 프로필 이미지
    private String positionName;         // 직책명 (변환)
}