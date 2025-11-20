package com.bandmate.member.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 회원 프로필 응답 DTO
 * 
 * ✅ 변경사항:
 * - positionCodes: 활동 포지션 코드 배열 추가
 * - positionNames: 활동 포지션 이름 배열 추가
 * - genderName: 성별 이름 추가
 * - activityAreaName: 활동 지역 이름 추가
 */
public record MemberProfileResponse(
    Long memberId,
    String memberNickname,
    String memberEmail,
    LocalDate memberBirthDate,
    
    // 코드
    String genderCode,
    String positionCode,              // DB 저장값 (예: "position_02,position_04")
    String activityAreaCode,
    String introContent,
    
    // ✅ 추가: 변환된 이름
    String genderName,                // 예: "남성"
    String activityAreaName,          // 예: "경기 안산시"
    List<String> positionCodes,       // 예: ["position_02", "position_04"]
    List<String> positionNames,       // 예: ["기타", "드럼"]
    
    // 기타
    String mainBand,
    Long profileFileId,
    LocalDateTime joinDate,
    LocalDateTime lastLoginDate
) {
    /**
     * 변환된 이름 없이 생성 (Service에서 변환 후 추가)
     */
    public static MemberProfileResponse withoutConversion(
        Long memberId,
        String memberNickname,
        String memberEmail,
        LocalDate memberBirthDate,
        String genderCode,
        String positionCode,
        String activityAreaCode,
        String introContent,
        String mainBand,
        Long profileFileId,
        LocalDateTime joinDate,
        LocalDateTime lastLoginDate
    ) {
        return new MemberProfileResponse(
            memberId, memberNickname, memberEmail, memberBirthDate,
            genderCode, positionCode, activityAreaCode, introContent,
            null, null, null, null,  // 변환값은 null
            mainBand, profileFileId, joinDate, lastLoginDate
        );
    }
    
    /**
     * 변환된 이름 추가
     */
    public MemberProfileResponse withConvertedNames(
        String genderName,
        String activityAreaName,
        List<String> positionCodes,
        List<String> positionNames
    ) {
        return new MemberProfileResponse(
            this.memberId, this.memberNickname, this.memberEmail, this.memberBirthDate,
            this.genderCode, this.positionCode, this.activityAreaCode, this.introContent,
            genderName, activityAreaName, positionCodes, positionNames,
            this.mainBand, this.profileFileId, this.joinDate, this.lastLoginDate
        );
    }
}