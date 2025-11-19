package com.bandmate.band.entity;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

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
}