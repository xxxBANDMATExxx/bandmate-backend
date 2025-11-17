package com.bandmate.studio.dto;

import java.util.List;

public record StudioReservationListResponseDTO(
	    Long studioSn,
	    String studioName,
	    List<StudioReservationResponseDTO> reservations
	) {}