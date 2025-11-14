package com.bandmate.studio.dto;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

@Data
public class RoomRequestDTO {
	private String roomName;
	private String roomContent;
	private BigDecimal area;
	private String roomSeparationCode;
	private Integer hourUnitPrice;
	private Integer minimumReservationHourBlock;
	private List<MultipartFile> images;
}
