package com.bandmate.trade.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TradePostDTO {
    
    private Long tradeNo;
    private Long postNO;
    private String dealAreaCode; 
    private String dealTypeCode; 
    private String instClsfCD; 
    private Long dealHopePrice; 
    private Long mbrId; 
    private String creationDate;
    private String writerNickname;
    private String BBSTitle;
    private String modelName;
    private String carouselPath;
}