package com.bandmate.studio.dto.reservation;

import java.util.List;

import lombok.Data;

@Data
public class ReservationRequestDTO {
    
	private Long roomSn;
    private String reservationDate;
    private List<TimeBlockRequestDTO> timeBlocks;
    
}