package com.bandmate.band.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BandRecruitment {
    
    // BANDRCRMTBBS 테이블
    private Long bandRcrmtPostNo;       // 밴드 모집글 번호 (PK)
    private Long bandId;                // 밴드 ID (FK)
    private String prfBgngAgeCd;        // 선호 시작 연령 코드
    private String prfEndAgeCd;         // 선호 종료 연령 코드
    private String areaCd;              // 활동 지역 코드
    private Long postNo;                // 게시글 번호 (FK → COMTNBBS)
    private String useYn;               // 사용 여부
    
    // JOIN으로 가져올 필드들
    private String bandName;            // 밴드 이름 (BAND 테이블)
    private String title;               // 제목 (COMTNBBS 테이블)
    private String content;             // 내용 (COMTNBBS 테이블)
    private Long writerMbrId;           // 작성자 ID (COMTNBBS 테이블)
    private String writerName;          // 작성자 닉네임 (MBR 테이블)
    private String writerProfileImg;    // 작성자 프로필 (MBR 테이블)
    private LocalDateTime regDate;      // 등록일 (COMTNBBS 테이블)
    
    // 코드명 (COMTNCD 테이블)
    private String ageRangeName;        // 연령대 이름
    private String genderName;          // 성별 이름
    private String regionName;          // 지역 이름
}