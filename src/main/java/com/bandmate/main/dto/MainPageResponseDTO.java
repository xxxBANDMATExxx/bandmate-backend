package com.bandmate.main.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 메인 페이지 전체 응답 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MainPageResponseDTO {
    
    private List<MainPopularPostDTO> popular;       // 인기 게시글 (밴드3 + 게스트3)
    private List<MainStudioDTO> studio;             // 합주실 최신 5개
    private List<MainPerformanceDTO> performance;   // 공연안내 최신 5개
    private List<MainTradeDTO> trade;               // 중고악기 최신 5개
}