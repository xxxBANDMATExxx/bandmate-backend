package com.bandmate.band.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
//import java.time.LocalDateTime; // 이 테이블에는 날짜/시간 컬럼이 명시되지 않아 일단 제외

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

//Table Name: BANDRCRMTBBS
public class BandRecruitment {
 
 // 밴드모집글 NO (PK)
 private Long bandRcrmtPostNo; 
 
 // 밴드코드(FK)-소속밴드
 private Long bandId; 
 
 // 선호시작나이(FK)-공통코드
 private String prfBgngAgeCd;
 
 // 선호종료나이(FK)-공통코드
 private String prfEndAgeCd;
 
 // 지역코드(FK)-공통코드
 private String areaCd;
 
 // 게시글 NO (FK) -> POST_NO 
 private Long postNo; 
 
 // 글사용여부
 private String useYn; // 'Y' 또는 'N'

}