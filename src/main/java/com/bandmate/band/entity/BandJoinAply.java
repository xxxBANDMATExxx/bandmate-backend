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
    private String appliedPositionCd;     // 신청한 포지션 코드 (새로 추가한 컬럼)
    private String joinSttsCd;            // 가입 상태 코드 (join_stts_cd_01: 신청)
    private LocalDate bandJoinAplyYmd;    // 신청일
    private String bandJoinAplyCn;        // 신청 내용
    
    // 조회용 추가 필드 (JOIN 결과)
    private Long bandId;                  // ✅ 밴드 ID 추가!
    private String bandName;              // 밴드명
    private String bandProfileImage;      // 밴드 프로필 이미지
    private String appliedPosition;       // 포지션명 (변환)
    private String joinStatus;            // 상태명 (변환)
}