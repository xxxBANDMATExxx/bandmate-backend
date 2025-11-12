package com.bandmate.member.entity;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Member {

    /**
     * 회원 ID
     */
    private String memberId;

    /**
     * 회원 비밀번호
     */
    private String memberPassword;

    /**
     * 회원 이메일
     */
    private String memberEmail;

    /**
     * 회원 등급 코드
     */
    private String memberGradeCode;

    /**
     * 닉네임
     */
    private String nickname;

    /**
     * 생년월일 (e.g., "1990-01-01")
     */
    private String birthDate;

    /**
     * 탈퇴 여부 (Y/N)
     */
    private char withdrawalYn;

    /**
     * 프로필 파일 ID
     */
    private Long profileFileId;

    /**
     * 활동 지역 코드
     */
    private String activityAreaCode;

    /**
     * 성별 코드 (SEXDSTN_CD)
     */
    private String genderCode;

    /**
     * 가입 일시
     */
    private LocalDateTime joinDate;

    /**
     * 최근 로그인 일시
     */
    private LocalDateTime lastLoginDate;

    /**
     * 포지션 코드
     */
    private String positionCode;
}
