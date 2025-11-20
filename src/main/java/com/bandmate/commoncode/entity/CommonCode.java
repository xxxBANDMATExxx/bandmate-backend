package com.bandmate.commoncode.entity;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CommonCode {
	// 개별 코드 ID (예: MALE)
    private String commonCodeDetailCode;
    
    // 그룹 ID (FK)
    private String commonCodeGroupCode;
    
    // 코드 이름 (예: 남성)
    private String commonCodeDetailName;
    
    // 사용 여부
    private String commonCodeDetailUsageYn;
    
    // 등록일
    private String commonCodeDetailRegisteredDate;
}
