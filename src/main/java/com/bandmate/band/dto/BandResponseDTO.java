package com.bandmate.band.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 밴드 상세 조회 응답 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BandResponseDTO {
    
    // 밴드 기본 정보
    private Long bandId;                    // 밴드 ID
    private String bandNm;                  // 밴드명
    private String areaCd;                  // 지역 코드
    private String areaName;                // 지역명 (변환)
    private String sexdstnCd;               // 성별 코드
    private String genderName;              // 성별명 (변환)
    private LocalDate bandFndnYmd;          // 결성일
    private String rprsFileIdx;             // 대표 이미지 파일 ID
    private String bandProfileImage;        // 대표 이미지 URL
    private String bandProfilePath;    // 밴드 프로필 이미지 filePath
    
    // 밴드 통계 정보
    private Integer memberCount;            // 멤버 수
    private Integer averageAge;             // 평균 연령
    
    // 장르 정보
    private List<String> genres;            // 장르 코드 리스트
    private String genreNames;              // 장르명 문자열 (예: "록/메탈/펑크")
    
    // 권한 정보
    private Boolean isMaster;               // 현재 사용자가 마스터인지 여부
    private Boolean isMember; 
}