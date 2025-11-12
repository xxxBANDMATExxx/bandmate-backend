package com.bandmate.studio.dto;

import java.sql.Time;
import java.util.List;

import lombok.Data;

@Data
public class StudioRequestDTO {
	private String studioName;
	private Time studioBeginningTime;
	private Time studioEndTime;
	private String studioTellephoneNumber;
	private String studioAddress;
	private String studioDetailAddress; 
	private List<RoomRequestDTO> rooms;
	private List<String> facilityCodes;
}
