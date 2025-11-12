package com.bandmate.studio.dto;

import java.math.BigDecimal;

public record RoomResponseDTO (
	    Long roomSn
	    , String roomNm
	    , String roomCn
	    , BigDecimal area
	    , String roomSeCd
	    , Integer hrUntprc
	    , Integer minRsvtHrBlck		
){}
