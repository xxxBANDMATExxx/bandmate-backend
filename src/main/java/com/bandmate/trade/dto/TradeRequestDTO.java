package com.bandmate.trade.dto;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

public class TradeRequestDTO {
	private String BBSTitle;
	private String dealTypeCd;
	private String dealAreaCd;
	private String instEquipmentClsfId;
	private String upInstEquipmentClsfId;
	private String modelName;
	private int dealHopePrice;
	private Long memberId;
	private String postContent;
	private List<MultipartFile> images;
}
