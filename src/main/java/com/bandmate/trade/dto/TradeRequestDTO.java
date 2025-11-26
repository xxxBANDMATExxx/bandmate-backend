package com.bandmate.trade.dto;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

@Data
public class TradeRequestDTO {
	private Long postNO;
	private Long tradeNo;
	private String BBSTitle;
	private String dealTypeCd;
	private String dealAreaCd;
	private String instEquipClsfId;
	private String upInstEquipClsfId;
	private String modelName;
	private Long dealHopePrice;
	private Long memberId;
	private String memberEmail;
	private String postContent;
	private List<MultipartFile> images;
}
