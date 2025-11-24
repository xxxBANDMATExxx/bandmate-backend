package com.bandmate.guest.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuestRcrmtBbs {
    
    // ======================================
    // GUESTRCRMTBBS 테이블 컬럼
    // ======================================
    private Long guestRecruitmentPostNo;       // 게스트 모집글 번호 (PK)
    
    // ✅ 작성자 ID (COMTNBBS의 WRTR_MBR_ID와 매핑됨)
    // XML에서 #{mbrId}로 사용되며, DB의 WRTR_MBR_ID 컬럼에 저장/조회됩니다.
    private Long mbrId;                  
    
    private String preferBeginAgeCd;         // 선호 시작 연령 코드
    private String preferEndAgeCd;          // 선호 종료 연령 코드
    private String areaCd;               // 지역 코드
    private Long postNo;                 // 게시글 번호 (FK -> COMTNBBS)
    private LocalDate actYmd;            // 활동 예정일
    
    // ✅ 선호 성별 코드 (XML의 #{prfSexdstnCd}와 매핑)
    private String prfSexdstnCd;         
    
    // ======================================
    // 조회 시 JOIN으로 가져올 추가 필드들 (COMTNBBS, MBR, 공통코드 등)
    // ======================================
    private String postTitle;              // 게시글 제목 (COMTNBBS)
    private String postContent;               // 게시글 내용 (COMTNBBS)
    private String bbsSeCd;              // 게시판 구분 코드 (COMTNBBS)
    
    private LocalDateTime firstRegDate;     // 등록일시 (COMTNBBS)
    private LocalDateTime lastModifyDate;   // 수정일시 (COMTNBBS)
    
    private String writerNickname;       // 작성자 닉네임 (MBR)
    private String writerProfileImg;     // 작성자 프로필 이미지 (MBR)
    
    private String provinceName;         // 시/도 이름 (공통코드)
    private String districtName;         // 시/군/구 이름 (공통코드)
    private String ageRange;             // 연령대 표시 문자열
    
    // ✅ 조회수 (COMTNBBS의 INQ_CNT 컬럼과 매핑)
    private Integer InquiryCount;          
    
    //private Integer likeCount;           // 좋아요 수
}