package com.bandmate.studio.dto;

import java.sql.Time;
import java.util.List;

public record StudioResponseDTO(
	    Long studioSn
	    , String studioNm
	    , Time studioBgngTm
	    , Time studioEndTm
	    , String studioTelno
	    , String studioAddr
	    , String studioDtlAddr
	    , String studioSttsCd
	    , List<RoomResponseDTO> rooms
	    , List<String> facilityCodes
	) {}
