package com.bandmate.commoncode.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 개별 코드 아이템 DTO
 * 프론트엔드에 전달할 코드 정보
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CodeItemDTO {
    
    // 코드값 (예: "age_01", "gender_01", "1100")
    private String code;
    
    // 코드명 (예: "10대", "남성", "서울")
    private String name;
}