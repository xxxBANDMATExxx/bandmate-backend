package com.bandmate.studio.dto;

import java.sql.Time;
import java.util.List;

public record StudioResponseDTO(
	    Long studioSn
	    , String studioName
	    , Time studioBeginningTime
	    , Time studioEndTime
	    , String studioTelephoneNumber
	    , String studioAddress
	    , String studioDetailAddress
	    , String studioStatusCode
	    , List<RoomResponseDTO> rooms
	    , List<String> facilityCodes
	) {}
