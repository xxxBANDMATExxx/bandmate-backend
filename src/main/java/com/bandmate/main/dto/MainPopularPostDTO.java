package com.bandmate.main.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 메인 페이지 인기 게시글 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MainPopularPostDTO {
    
    // 공통 필드
    private Long id;                    // 게시글 ID
    private String postType;            // 'band' 또는 'guest'
    private String title;               // 제목
    private String thumbnail;           // 썸네일 이미지 URL
    private String region;              // 지역
    private String ages;                // 연령대
    private String gender;              // 성별
    private String author;              // 작성자 닉네임
    private Integer views;              // 조회수
    private String bandName;            // 밴드명 (band인 경우만)
}