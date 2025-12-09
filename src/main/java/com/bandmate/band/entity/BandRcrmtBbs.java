package com.bandmate.band.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 밴드 모집글 엔티티
 * 테이블명: BANDRCRMTBBS
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BandRcrmtBbs {
    // BANDRCRMTBBS 테이블
    private Long bandRcrmtPostNo;      // PK (AUTO_INCREMENT)
    private Long bandId;                // FK → BAND
    private Long postNo;                // FK → COMTNBBS
    private String prfBgngAgeCd;        // 시작 연령대 코드
    private String prfEndAgeCd;         // 종료 연령대 코드
    private String areaCd;              // 지역 코드
    private String sexdstnCd;           // 성별 코드
    private Integer inqCnt;  // 조회수
    private String useYn;               // 사용 여부 (Y/N)
    
    // COMTNBBS 테이블 필드 (JOIN용)
    private String postTtl;             // 제목
    private String postCn;              // 내용
    private Long wrtrMbrId;             // 작성자 ID
    private String bbsSeCd;             // 게시판 구분 코드
    private LocalDateTime frstRegDt;    // 등록일시
    private LocalDateTime lastMdfcnDt;  // 수정일시
    
    // 추가 정보 (응답용)
    private String bandName;            // 밴드명
    private String writerNickname;      // 작성자 닉네임
    
    // ========================================
    // ✅ 새로 추가된 필드들
    // ========================================
    
    // 작성자 프로필
    private String writerProfileImage;  // 작성자 프로필 이미지 fileIdx
    private String writerProfilePath;  // 작성자 프로필 이미지 filePath
    
    // 밴드 정보
    private String bandAreaCd;          // 밴드 지역 코드
    private String bandGender;          // 밴드 성별
    private LocalDate bandFoundedDate;  // 밴드 결성일
    private String bandProfileImage;    // 밴드 프로필 이미지 fileIdx
    private String bandProfilePath;    // 밴드 프로필 이미지 filePath
    private Integer bandMemberCount;    // 밴드 인원수
    private String bandGenres;          // 밴드 장르 ("록/메탈")
    
    // 지역 정보
    private String regionName;          // 시/도 이름 ("경남")
    private String regionFullName;      // 전체 지역 이름 ("경남 산청군")
}