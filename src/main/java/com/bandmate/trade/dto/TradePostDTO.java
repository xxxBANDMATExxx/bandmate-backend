package com.bandmate.trade.dto;

import com.bandmate.trade.entity.Trade;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TradePostDTO {
	private Long tradeNO;
	private String BBSTitle;
	private String tradeAreaCD;
	private String tradeTypeCD;
	private String instClsfCD;
	private int dealPrice;
	private Long memberId;
	private String creationDate;
	
	
    public static TradePostDTO from(Trade trade) {
        return new TradePostDTO(
            trade.getTradeNO(),
            trade.getBBSTitle(),       
            trade.getDealAreaCode(),  
            trade.getDealTypeCode(), 
            trade.getInstClsfCode(), 
            trade.getDealHopePrice(),
            trade.getMbrId(),         
            trade.getCreationDate()  
        );
	}
}
