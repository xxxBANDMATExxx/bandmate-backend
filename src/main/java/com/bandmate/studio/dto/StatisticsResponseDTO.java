package com.bandmate.studio.dto;

public record StatisticsResponseDTO(
	    Long studioSn,
	    String studioName,
	    Integer todayReservationCount,
	    Integer monthlyReservationCount,
	    Integer monthlyRevenue
	) {}