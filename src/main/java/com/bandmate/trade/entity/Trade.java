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
	private String dealAreaName;
	private int dealHopePrice;
	private String instEquipmentId;
	private String bbsTitle;
	private String postContent;
	private String InstClsfCode;
	private String instEquipClsfName;
	private String creationDate;
	private String writerNickname;
}