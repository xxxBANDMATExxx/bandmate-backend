package com.bandmate.studio.dto;

import java.util.List;

public record AvailableTimesResponseDTO(
    Long roomSn,
    String roomName,
    String reservationDate,
    Integer hourUnitPrice,
    Integer minimumReservationHourBlock,
    OperatingHoursDTO operatingHours,
    List<AvailableTimeBlockDTO> availableTimeBlocks
) {}