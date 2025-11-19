package com.bandmate.band.dto;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import lombok.Data;

/**
 * 밴드 모집글 작성 요청 DTO
 */
@Data
public class BandRecruitRequestDTO {

    private Long bandId;                    // 밴드 ID
    private String title;                   // 제목
    private String content;                 // 내용
    private List<String> positions;         // 모집 포지션 코드 리스트
    private String startAge;                // 시작 연령대 코드 (예: age_01)
    private String endAge;                  // 종료 연령대 코드 (예: age_03)
    private String gender;                  // 성별 코드 (예: gender_01)
    private String regionCd;                // 지역 코드 (예: region_cd_1168)
    private List<MultipartFile> images;     // 이미지 파일들
}