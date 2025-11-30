package com.bandmate.studio.dto.reservation;

import java.time.LocalDate;
import java.util.List;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class PaymentConfirmResponseDTO {
    
	// 1. 식별자
    private String orderId;           
    
    // 2. 예약 정보
    private String studioName;        
    private String roomName;          
    private LocalDate reservationDate;
    private List<String> timeSlots;   
    private Integer totalUsageHours;  
    
    // 3. 결제 정보
    private Integer totalAmount;      
    private String paymentStatus;     
}