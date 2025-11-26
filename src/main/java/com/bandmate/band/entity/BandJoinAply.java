package com.bandmate.band.entity;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 밴드 가입 신청 엔티티
 * 테이블명: BANDJOINAPLY
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BandJoinAply {
    
    // PK
    private Long bandJoinAplySn;          // 밴드 가입 신청 일련번호
    
    // FK
    private Long bandRcrmtPostNo;         // 밴드 모집글 번호
    private Long mbrId;                   // 회원 ID
    
    // 신청 정보
    private String appliedPositionCd;     // 신청한 포지션 코드
    private String joinSttsCd;            // 가입 상태 코드
    private LocalDate bandJoinAplyYmd;    // 신청일
    private String bandJoinAplyCn;        // 신청 내용
    
    // 조회용 추가 필드 (JOIN 결과)
    private Long bandId;                  // 밴드 ID
    private String bandName;              // 밴드명
    private String bandProfileImage;      // 밴드 프로필 이미지
    private String bandProfilePath;    // 밴드 프로필 이미지 filePath
    private String appliedPosition;       // 포지션명 (변환)
    private String joinStatus;            // 상태명 (변환)
    
    // ✅ 신규: 신청자 정보 (밴드마스터가 신청자 목록 볼 때 필요)
    private String memberNickname;        // 신청자 닉네임
    private String memberProfileImage;    // 신청자 프로필 이미지
}