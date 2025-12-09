package com.bandmate.guest.dto;

import java.time.LocalDate;
import java.util.List;

import com.bandmate.guest.entity.RcrmtPositionGuest;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuestApplicationResponseDTO {
    
    // 신청 기본 정보
    private Long guestAplyId;                   // 신청 ID
    private Long guestRecruitmentPostNo;        // 모집글 번호
    private String postTitle;                   // 모집글 제목
    private String areaCd;						// 모집글 활동지역
    private LocalDate actYmd;					// 모집글 활동 예정일
    // 신청자 정보
    private Long mbrId;                         // 신청자 ID
    private String applicantNickname;           // 신청자 닉네임
    private String applicantProfileImg;         // 신청자 프로필 이미지
    private String applicantGender;             // 신청자 성별
    private String applicantLocation;           // 신청자 활동 지역
    private String rcrmtCmplYn;
    // 신청 내용
    private String guestAplyCn;             // 신청 내용
    private List<RcrmtPositionGuest> appliedDetails;	// 신청 포지션 상세 정보
    
    // 상태
    private String joinSttsCd;                  // 상태 (pending/accepted/rejected)
    private LocalDate guestAplyYmd;        // 신청 등록일 (GUEST_APLY_YMD)
    
    
    //private LocalDateTime lastUpdtDt;           // 신청 수정일
    
    // 경력 정보
    private String bandExperience;              // 밴드 경력 요약 (총 3년 4개월)
    private Integer guestExperienceCount;       // 게스트 경험 횟수
}