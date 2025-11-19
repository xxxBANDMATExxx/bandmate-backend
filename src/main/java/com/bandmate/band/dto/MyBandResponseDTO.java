package com.bandmate.band.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 내 밴드 목록 응답 DTO (밴드마스터만)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MyBandResponseDTO {

    private Long bandId;            // 밴드 ID
    private String bandName;        // 밴드명
}