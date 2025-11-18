package com.bandmate.band.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BandRecruitmentResponseDTO {
    
    // 게시글 ID
    private Long bandRcrmtPostNo;           // 밴드 모집글 번호
    
    // 밴드 정보
    private Long bandId;                    // 밴드 ID
    private String bandName;                // 밴드 이름
    
    // 게시글 기본 정보
    private String title;                   // 제목
    private String content;                 // 내용
    
    // 모집 조건
    private List<String> positions;         // 모집 포지션 코드 리스트
    private List<String> positionNames;     // 모집 포지션 이름 리스트 (보컬, 기타...)
    private String startAge;                // 선호 시작 연령 코드
    private String endAge;                  // 선호 종료 연령 코드
    private String ageRange;                // 연령대 (예: "20대 ~ 30대")
    private String gender;                  // 선호 성별 코드
    private String genderName;              // 성별 이름 (남성, 여성, 혼성)
    private String regionCd;                // 활동 지역 코드
    private String regionName;              // 지역 이름 (서울 강남구)
    
    // 작성자 정보
    private Long writerMbrId;               // 작성자 회원 ID
    private String writerName;              // 작성자 닉네임
    private String writerProfileImg;        // 작성자 프로필 이미지
    
    // 날짜
    private LocalDateTime regDate;          // 등록일
    
    // 이미지
    private List<String> images;            // 이미지 URL 리스트
}