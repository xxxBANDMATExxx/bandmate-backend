package com.bandmate.band.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 내 밴드 목록 응답 DTO (밴드마스터만)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MyBandResponseDTO {

    private Long bandId;            
    private String bandName;        
    private String bandProfileImage; 
    private Integer memberCount;  
    private String bandProfilePath;    
    
    public MyBandResponseDTO(Long bandId, String bandName) {
        this.bandId = bandId;
        this.bandName = bandName;
    }
}