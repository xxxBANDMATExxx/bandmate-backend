package com.bandmate.studio.dto.reservation;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PaymentConfirmRequestDTO {
    
    private String paymentKey;
    private String orderId;
    private Integer amount;
    
}