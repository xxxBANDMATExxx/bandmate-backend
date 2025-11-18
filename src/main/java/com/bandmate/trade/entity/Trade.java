package com.bandmate.trade.entity;

import lombok.Data;

@Data
public class Trade {
	private Long tradeNO;
	private Long mbrId;
	private Long postNO;
	private String modelName;
	private String dealTypeCode;
	private String dealAreaCode;
	private int dealHopePrice;
	private String instEquipmentId;
}
