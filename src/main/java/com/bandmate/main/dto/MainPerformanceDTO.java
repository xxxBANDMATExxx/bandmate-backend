package com.bandmate.main.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 메인 페이지 공연안내 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MainPerformanceDTO {
    
    private Long id;                    // 공연안내 게시글 ID (EVENT_POST_NO)
    private String title;               // 제목
    private String location;            // 공연장 주소
    private LocalDateTime date;         // 공연 시작일시
    private Integer fee;                // 입장료
    private String region;              // 지역명
}