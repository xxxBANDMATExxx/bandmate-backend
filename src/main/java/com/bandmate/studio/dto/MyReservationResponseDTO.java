package com.bandmate.studio.dto;

import java.util.List;

public record MyReservationResponseDTO(
	    Long reservationSn,
	    String orderId,
	    String reservationDate,
	    String studioName,
	    String roomName,
	    List<TimeBlockResponseDTO> timeBlocks,
	    Integer minimumReservationHourBlock,
	    Integer totalAmount,
	    String reservationStatus,
	    String createdAt
	) {}