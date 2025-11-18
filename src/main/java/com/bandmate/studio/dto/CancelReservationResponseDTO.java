package com.bandmate.studio.dto;

public record CancelReservationResponseDTO(
	    Long reservationSn,
	    String canceledBy,  // "BUYER" or "SELLER"
	    String cancelDateTime,
	    String cancelReason, 
	    String message
	) {}