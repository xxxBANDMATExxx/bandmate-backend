package com.bandmate.studio.dto.studio;

import java.util.List;

import lombok.Data;

@Data
public class StudioRequestDTO {
	private String studioName;
	private String studioBeginningTime;
	private String studioEndTime;
	private String studioTelephoneNumber;
	private String studioAddress;
	private String studioDetailAddress; 
	private List<RoomRequestDTO> rooms;
	private List<String> facilityCodes;
}
