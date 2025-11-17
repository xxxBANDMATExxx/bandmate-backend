package com.bandmate.studio.dto;

import java.util.List;

public record ReservationResponseDTO(
    Long reservationSn,
    String orderId,
    Long roomSn,
    String roomName,
    String studioName,
    String reservationDate,
    Integer totalAmount,
    String reservationStatus,
    List<TimeBlockResponseDTO> timeBlocks,
    String createdAt
) {}