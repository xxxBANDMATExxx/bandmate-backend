package com.bandmate.studio.dto;

import java.util.List;

public record ReservationDetailResponseDTO(
    Long reservationSn,
    String orderId,
    RoomInfoDTO room,
    String reservationDate,
    Integer totalAmount,
    String reservationStatus,
    List<TimeBlockResponseDTO> timeBlocks,
    BookerInfoDTO booker,
    String createdAt
) {}