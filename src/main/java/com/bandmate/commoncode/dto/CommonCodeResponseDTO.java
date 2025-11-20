package com.bandmate.commoncode.dto;

import java.util.List;

import com.bandmate.commoncode.entity.GroupCode;
import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

/**
 * 공통코드 응답 DTO
 * 프론트엔드에 전달할 전체 공통코드 구조
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CommonCodeResponseDTO {
    
    // 연령대 목록 (comm_group_04)
    private List<CodeItemDTO> ages;
    
    // 성별 목록 (comm_group_03)
    private List<CodeItemDTO> genders;
    
    // 장르 목록 (comm_group_07)
    private List<CodeItemDTO> genres;
    
    // 시/도 목록 (region_cd_NNNN, 끝이 00인 것)
    private List<CodeItemDTO> provinces;
    
    // 전체 지역 목록 (region_cd_NNNN, 시/도 + 시/군/구 전부)
    private List<CodeItemDTO> allRegions;
    
    private List<CodeItemDTO> positions;
    
    // 도지역 목록 
    private GroupCode tradeRegions;

    // 중고악기 게시글 타입 
    private GroupCode tradeTypes;
    
}