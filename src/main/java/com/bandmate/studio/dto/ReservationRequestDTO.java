package com.bandmate.studio.dto;

import java.util.List;

import lombok.Data;

@Data
public class ReservationRequestDTO {
    private Long roomSn;
    private String reservationDate;  // "2025-11-19" 형식
    private List<TimeBlockRequestDTO> timeBlocks;
}