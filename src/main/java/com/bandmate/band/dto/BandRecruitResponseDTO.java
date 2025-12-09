package com.bandmate.band.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.bandmate.file.dto.FileResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 밴드 모집글 응답 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BandRecruitResponseDTO {
    
    // 모집글 기본
    private Long bandRcrmtPostNo;           // 모집글 번호
    private Long bandId;                    // 밴드 ID
    private String bandName;                // 밴드명
    private Long postNo;                    // 게시글 번호
    private String title;                   // 제목
    private String content;                 // 내용
    private Integer viewCount;
    
    // 모집 포지션
    private List<String> positions;         // 모집 포지션 코드 리스트
    
    // 선호 조건
    private String startAge;                // 시작 연령대
    private String endAge;                  // 종료 연령대
    private String gender;                  // 성별
    private String regionCd;                // 지역 코드
    
    // 작성자 정보
    private Long writerMbrId;               // 작성자 ID
    private String writerNickname;          // 작성자 닉네임
    private String writerProfileImage;      // 작성자 프로필 이미지 URL
    
    // 밴드 상세 정보
    private String bandAreaCd;              // 밴드 지역 코드
    private String bandGender;              // 밴드 성별
    private LocalDate bandFoundedDate;      // 밴드 결성일
    private String bandProfileImage;        // 밴드 프로필 이미지 URL
    private Integer bandMemberCount;        // 밴드 인원수
    private String bandGenres;              // 밴드 장르 ("록/메탈")
    
    // 지역 정보
    private String regionName;              // 시/도 이름 ("경남")
    private String regionFullName;          // 전체 지역 이름 ("경남 산청군")
    
    // 메타 정보
    private LocalDateTime regDt;            // 등록일시
    private List<FileResponseDTO> images;   // 이미지 목록
}