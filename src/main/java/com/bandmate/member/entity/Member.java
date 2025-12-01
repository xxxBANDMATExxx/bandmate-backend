package com.bandmate.member.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Member {

    private Long memberId;					// 회원 ID(PK)
    @ToString.Exclude
    private String memberPassword;			// 회원 비밀번호
    private String memberEmail;				// 회원 이메일
    private String memberGradeCode;			// 회원 등급 코드
    private String memberNickname;				// 닉네임
    private LocalDate memberBirthDate;			// 생년월일
    private boolean memberWithdrawalYn;			// 탈퇴 여부 (Y/N)
    private String activityAreaCode;		// 활동 지역 코드
    private String genderCode;				// 성별 코드성별 코드 (SEXDSTN_CD)
    private LocalDateTime joinDate;			// 가입 일시
    private LocalDateTime lastLoginDate;	// 최근 로그인 일시
    private String positionCode;			// 포지션 코드
    private String genreCode;				// 장르 코드
    private String introContent;					// 자기소개
    private String profileFileId;				//프로필 파일 ID
}
