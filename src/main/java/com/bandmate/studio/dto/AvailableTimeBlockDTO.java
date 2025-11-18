package com.bandmate.studio.dto;

public record AvailableTimeBlockDTO(
    String startTime,      // "09:00"
    String endTime,        // "11:00"
    Boolean isAvailable    // true/false
) {}