package com.bandmate.studio.dto;

import lombok.Data;

@Data
public class CancelReservationRequestDTO {
    private String cancelReason;  // 취소 사유
}