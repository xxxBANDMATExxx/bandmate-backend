package com.bandmate.studio.dto;

import lombok.Data;

@Data
public class TimeBlockRequestDTO {
    private String startTime;  // "11:00"
    private String endTime;    // "13:00"
}