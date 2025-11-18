package com.bandmate.band.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BandRecruitmentRequestDTO {
    
    // 밴드 정보
    private Long bandId;                    // 밴드 ID
    
    // 게시글 기본 정보
    private String title;                   // 제목
    private String content;                 // 내용
    
    // 모집 조건
    private List<String> positions;         // 모집 포지션 (cfm_position_cd_01, cfm_position_cd_02...)
    private String startAge;                // 선호 시작 연령 (age_01, age_02...)
    private String endAge;                  // 선호 종료 연령
    private String gender;                  // 선호 성별 (gender_01, gender_02, gender_03)
    private String regionCd;                // 활동 지역 (region_cd_1168...)
    
    // 이미지
    private List<MultipartFile> images;     // 업로드할 이미지 파일들 (최대 3개)
}