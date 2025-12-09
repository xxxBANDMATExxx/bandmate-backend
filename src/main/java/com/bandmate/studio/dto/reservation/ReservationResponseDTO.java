package com.bandmate.studio.dto.reservation;

import java.util.List;

import com.bandmate.studio.dto.TimeBlockResponseDTO;

import lombok.Data;

@Data
public class ReservationResponseDTO {

    private Long reservationSn;
    private String orderId;
    private Long roomSn;
    private String roomName;
    private String studioName;
    private String reservationDate;
    private Integer totalAmount;
    private String reservationStatus;
    private List<TimeBlockResponseDTO> timeBlocks;
    private String createdAt;

}