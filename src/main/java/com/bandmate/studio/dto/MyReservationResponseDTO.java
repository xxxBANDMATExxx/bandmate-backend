package com.bandmate.studio.dto;

public record MyReservationResponseDTO(
	    Long reservationSn,
	    String orderId,
	    String reservationDate,
	    String studioName,
	    String roomName,
	    String timeBlocks,  // "11:00-13:00, 13:00-15:00"
	    Integer totalAmount,
	    String reservationStatus,
	    String createdAt
	) {}