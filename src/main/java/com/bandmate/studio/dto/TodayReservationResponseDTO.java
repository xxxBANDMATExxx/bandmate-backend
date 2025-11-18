package com.bandmate.studio.dto;

public record TodayReservationResponseDTO(
	    Long reservationSn,
	    String roomName,
	    String timeSlot,  // "09:00 - 11:00"
	    String bookerName,
	    String status
	) {}