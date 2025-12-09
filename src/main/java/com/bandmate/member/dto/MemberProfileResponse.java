package com.bandmate.member.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 회원 프로필 응답 DTO
 */
public record MemberProfileResponse(
    Long memberId,
    String memberNickname,
    String memberEmail,
    LocalDate memberBirthDate,
    
    // 코드 (DB 원본)
    String genderCode,
    String positionCode,
    String activityAreaCode,
    String introContent,
    
    // ✅ 변환된 데이터 (한글 이름 & 이미지 URL)
    String genderName,
    String activityAreaName,
    List<String> positionCodes,
    List<String> positionNames,
    String profileImage,         // ✅ 이미지 경로 필드
    
    // 기타
    String mainBand,
    String profileFileId,
    LocalDateTime joinDate,
    LocalDateTime lastLoginDate
) {
    /**
     * 1. 변환 전 생성 (Service 내부용)
     * - 변환될 필드들(이름, 이미지 등)은 null로 초기화
     */
    public static MemberProfileResponse withoutConversion(
        Long memberId, String memberNickname, String memberEmail, LocalDate memberBirthDate,
        String genderCode, String positionCode, String activityAreaCode, String introContent,
        String mainBand, String profileFileId, LocalDateTime joinDate, LocalDateTime lastLoginDate
    ) {
        return new MemberProfileResponse(
            memberId, memberNickname, memberEmail, memberBirthDate,
            genderCode, positionCode, activityAreaCode, introContent,
            null, null, null, null, null, // ✅ 순서대로: genderName, activityAreaName, positionCodes, positionNames, profileImage
            mainBand, profileFileId, joinDate, lastLoginDate
        );
    }
    
    /**
     * 2. 변환된 데이터 주입 (최종 반환용)
     * ✅ 수정: profileImage 파라미터 추가
     */
    public MemberProfileResponse withConvertedNames(
        String genderName,
        String activityAreaName,
        List<String> positionCodes,
        List<String> positionNames,
        String profileImage // ✅ 여기에 이미지 경로를 받도록 추가!
    ) {
        return new MemberProfileResponse(
            this.memberId, this.memberNickname, this.memberEmail, this.memberBirthDate,
            this.genderCode, this.positionCode, this.activityAreaCode, this.introContent,
            // ✅ 받은 데이터 주입
            genderName, activityAreaName, positionCodes, positionNames, profileImage, 
            this.mainBand, this.profileFileId, this.joinDate, this.lastLoginDate
        );
    }
}