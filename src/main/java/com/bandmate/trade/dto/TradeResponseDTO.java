package com.bandmate.trade.dto;

import java.util.List;

import com.bandmate.file.dto.FileResponseDTO;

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
public class TradeResponseDTO {

    private Long tradeNo;
    private Long postNO;
    private String instEquipmentId;
    private String instEquipClsfName;
    private String modelName;
    private String dealTypeCode;
    private String dealAreaCode;
    private String dealAreaName;
	private String dealTypeName;
    private Long dealHopePrice;
    private String bbsTitle;
    private String postContent;
    private Long mbrId;
    private String memberEmail;
    private String writerNickname;
    private String creationDate;
    private List<FileResponseDTO> imageFileInfo;
    
    
    public static TradeResponseDTO from(TradeRequestDTO requestDTO) {
        return TradeResponseDTO.builder()
                .tradeNo(requestDTO.getTradeNo())
                .postNO(requestDTO.getPostNO())
                .dealTypeCode(requestDTO.getDealTypeCd()) 
                .dealAreaCode(requestDTO.getDealAreaCd()) 
                .modelName(requestDTO.getModelName())
                .dealHopePrice(requestDTO.getDealHopePrice())
                .instEquipmentId(requestDTO.getInstEquipClsfId())
                .bbsTitle(requestDTO.getBBSTitle())
                .postContent(requestDTO.getPostContent())
                .mbrId(requestDTO.getMemberId())
                .build();
    }
}