package com.bandmate.studio.dto;

import java.math.BigDecimal;
import java.util.List;

import com.bandmate.file.dto.FileResponseDTO;

public record RoomResponseDTO (
	    Long roomSn
	    , String roomNm
	    , String roomCn
	    , BigDecimal area
	    , String roomSeCd
	    , Integer hrUntprc
	    , Integer minRsvtHrBlck
	    , List<FileResponseDTO> images
){}
