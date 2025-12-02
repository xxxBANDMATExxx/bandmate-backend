package com.bandmate.studio.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.bandmate.file.dto.FileResponseDTO;
import com.fasterxml.jackson.annotation.JsonFormat;

public record ReservationDetailResponseDTO(
	// 1. 예약 정보 (Reservation Entity/DTO에서 매핑)
    Long reservationSn,
    String orderId,
    String status,
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime createdAt,
    LocalDate date,
    List<TimeBlockResponseDTO> timeBlocks,
    Integer totalHours,
    
 // 2. 스튜디오 정보 (Studio Entity/DTO에서 매핑)
    String studioName,
    String studioAddress,
    String studioPhone,
    String roomName,
    BigDecimal roomSize,
    List<FileResponseDTO> roomImages,
		
 // 3. 결제 정보 (Payment Entity/DTO에서 매핑)
    Integer totalAmount, // totalAmount로도 불릴 수 있음
    String paymentMethod,
    String paymentKey,
    
 // 4. 고객 정보 (Member Entity/DTO에서 매핑)
    String customerName,
    String customerEmail
) {}