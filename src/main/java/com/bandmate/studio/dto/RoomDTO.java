package com.bandmate.studio.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class RoomDTO {
	private Long roomId;
    private String roomName;
    private String roomContent;
    private BigDecimal area;
    private String roomSeparationCode;
    private Integer hourUnitPrice;
    private Integer minReservationHourBlock;
}
