package com.bandmate.trade.dto;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TradeResponseDTO{

	private Long tradeNo;
    private String modelName;
    private String dealTypeCd;
    private String dealAreaCd;
    private int dealHopePrice;
    private String instEquipmentId;
    
    public static TradeResponseDTO from(TradeRequestDTO requestDTO) {
        return TradeResponseDTO.builder()
                .tradeNo(requestDTO.getTradeNo())
                .modelName(requestDTO.getModelName())
                .dealTypeCd(requestDTO.getDealTypeCd()) 
                .dealAreaCd(requestDTO.getDealAreaCd()) 
                .dealHopePrice(requestDTO.getDealHopePrice())
                .instEquipmentId(requestDTO.getInstEquipClsfId()) // TradeRequestDTO 필드명에 맞춰 매핑
              //  .imageUrls(null) // 파일 경로는 나중에 따로 처리하거나 null로 둡니다.
                .build();
	};
}