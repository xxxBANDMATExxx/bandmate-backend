package com.bandmate.studio.dto.studio;

import java.util.List;

public record StudioResponseDTO(
	    Long studioSn
	    , String studioName
	    , String studioBeginningTime
	    , String studioEndTime
	    , String studioTelephoneNumber
	    , String studioAddress
	    , String studioDetailAddress
	    , String studioStatusCode
	    , String regionCode
	    , List<RoomResponseDTO> rooms
	    , List<String> facilityCodes
	) {}
