package com.bandmate.studio.dto.reservation;

import java.util.List;

public record BookedTimesResponseDTO(
    Long roomSn,
    String roomName,
    String reservationDate,
    Integer hourUnitPrice,
    Integer minimumReservationHourBlock,
    String operatingStartTime,      // 👈 "10:00"
    String operatingEndTime,        // 👈 "21:00"
    List<String> bookedTimeBlocks   // 👈 ["11:00-12:00", ...]
) {}