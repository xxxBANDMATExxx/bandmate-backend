package com.bandmate.studio.dto;

public record StudioReservationResponseDTO(
	    Long reservationSn,
	    String orderId,
	    String reservationDate,
	    String roomName,
	    String timeBlocks,
	    String bookerName,
	    String bookerPhone,
	    Integer totalAmount,
	    String reservationStatus,
	    String createdAt
	) {}