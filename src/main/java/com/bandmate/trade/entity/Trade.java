package com.bandmate.trade.entity;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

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
	private String BBSTitle;
	private String InstClsfCode;
	private String CreationDate;
	private List<MultipartFile> images;
}