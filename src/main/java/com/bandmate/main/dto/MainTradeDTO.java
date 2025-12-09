package com.bandmate.main.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 메인 페이지 중고악기 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MainTradeDTO {
    
    private Long id;                    // 중고악기 게시글 ID (TRADE_POST_NO)
    private String title;               // 제목
    private Integer price;              // 거래 희망가격
    private String location;            // 거래 지역
    private String region;              // 지역명
}