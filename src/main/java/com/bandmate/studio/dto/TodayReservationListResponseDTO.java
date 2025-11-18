package com.bandmate.studio.dto;

import java.util.List;

public record TodayReservationListResponseDTO(
	    Long studioSn,
	    String studioName,
	    String date,
	    List<TodayReservationResponseDTO> todayReservations
	) {}