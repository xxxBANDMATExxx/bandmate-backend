package com.bandmate.trade.entity;

import java.util.List;

import com.bandmate.file.dto.FileResponseDTO;

import lombok.Data;

@Data
public class Trade {
	private Long tradeNo;
	private Long mbrId;
	private Long postNO;
	private String modelName;
	private String dealTypeCode;
	private String dealAreaCode;
	private String dealAreaName;
	private String dealTypeName;
	private Long dealHopePrice;
	private String instEquipmentId;
	private String bbsTitle;
	private String postContent;
	private String InstClsfCode;
	private String instEquipClsfName;
	private String creationDate;
	private String memberEmail;
	private String writerNickname;
	private List<FileResponseDTO> imageFileInfo;
	
}