package com.bandmate.trade.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TradeResponseDTO{

	private Long tradeNo;
    private String modelName;
    private String dealTypeCd;
    private String dealAreaCd;
    private int dealHopePrice;
    private String instEquipmentId;
};