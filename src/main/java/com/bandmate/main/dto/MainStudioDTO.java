package com.bandmate.main.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 메인 페이지 합주실 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MainStudioDTO {
    
    private Long id;                    // 합주실 게시글 ID (STUDIO_BBS_SN)
    private String title;               // 제목
    private String location;            // 위치 (STUDIO_ADDR)
    private Integer price;              // 시간당 가격 (HR_UNTPRC)
    private String region;              // 지역명
}