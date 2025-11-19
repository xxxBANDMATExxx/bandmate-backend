package com.bandmate.band.dto;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import lombok.Data;

/**
 * 밴드 생성 요청 DTO
 * 프론트엔드에서 전달받는 밴드 생성 데이터
 */
@Data
public class BandRequestDTO {
    
    // 밴드명
    private String bandname;
    
    // 성별 코드 (예: gender_01)
    private String gender;
    
    // 지역 코드 - 소분류만 (예: region_cd_1123)
    private String district;
    
    // 밴드 결성일 (예: 2024-01-01)
    private String formationDate;
    
    // 장르 코드 리스트 (최대 3개, 예: [genre_cd_1000, genre_cd_1001])
    private List<String> genre;
    
    // 밴드 대표 이미지 파일
    private MultipartFile image;
}