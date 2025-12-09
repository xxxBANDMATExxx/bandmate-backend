package com.bandmate.band.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 밴드 가입 신청 응답 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BandJoinApplyResponseDTO {
    
    // 신청 정보
    private Long bandJoinAplySn;          // 신청 ID
    private Long bandRcrmtPostNo;         // 모집글 번호
    private Long bandId;                  // 밴드 ID
    
    // 밴드 정보
    private String bandName;              // 밴드명
    private String bandProfileImage;      // 밴드 프로필 이미지 URL
    private String bandProfilePath;    // 밴드 프로필 이미지 filePath
    
    // 신청 내용
    private String appliedPositionCd;     // 신청 포지션 코드
    private String appliedPosition;       // 신청 포지션명 (변환)
    private String message;               // 신청 내용
    
    // 상태 정보
    private String joinSttsCd;            // 상태 코드
    private String joinStatus;            // 상태명 (변환)
    private LocalDate applyDate;          // 신청일
    
    
    private String memberNickname;        // 신청자 닉네임
    private String memberProfileImage;    // 신청자 프로필 이미지 URL
    private String memberAge;             // 신청자 나이
    private String memberGender;          // 신청자 성별
    private String memberLocation;        // 신청자 활동지역 
    private String memberInstrument;      // 신청자 주 악기 
}