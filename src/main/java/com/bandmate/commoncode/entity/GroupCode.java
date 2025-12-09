package com.bandmate.commoncode.entity;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GroupCode {
		
	// 그룹 ID (예: GRP_GND)
    private String commonCodeGroupCode; 
    
    // 그룹 이름 (예: 성별 구분 코드)
    private String commonCodeGroupName; 
    
    // 등록일
    private String commonCodeGroupRegisteredDate;
    
    private List<CommonCode> commonCodeList;
}
