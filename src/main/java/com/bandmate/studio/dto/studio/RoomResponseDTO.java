package com.bandmate.studio.dto.studio;

import java.math.BigDecimal;
import java.util.List;

import com.bandmate.file.dto.FileResponseDTO;

public record RoomResponseDTO (
	    Long roomSn
	    , String roomName
	    , String roomContent
	    , BigDecimal area
	    , String roomSeparationCode
	    , Integer hourUnitPrice
	    , Integer minimumReservationHourBlock
	    , List<FileResponseDTO> images
){}
