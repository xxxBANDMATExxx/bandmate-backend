package com.bandmate.commoncode.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bandmate.commoncode.dto.CodeItemDTO;
import com.bandmate.commoncode.dto.CommonCodeResponseDTO;
import com.bandmate.commoncode.entity.COMTNCD;
import com.bandmate.commoncode.entity.GroupCode;
import com.bandmate.commoncode.mapper.CommonCodeMapper;

import lombok.RequiredArgsConstructor;

/**
 * 공통코드 서비스
 * DB에서 조회한 공통코드를 그룹별로 분류하여 반환
 */
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Service
public class CommonCodeService {

    private final CommonCodeMapper commonCodeMapper;
   
    public CommonCodeResponseDTO getCommonCodesByGroupCode(List<String> typeList) {
    	var groupCodeList = commonCodeMapper.getCommonCodesByGroupCode(typeList);
    	
    	// 2. 응답 DTO 생성
        CommonCodeResponseDTO response = new CommonCodeResponseDTO();
    	
    	var tradeTypes = groupCodeList.stream()
					    			  .filter(groupCode -> "comm_group_17".equals(groupCode.getCommonCodeGroupCode()))
					    			  .toList().get(0);
    	var tradeRegions = groupCodeList.stream()
						    			.filter(groupCode -> "comm_group_18".equals(groupCode.getCommonCodeGroupCode()))
						    			.toList().get(0);
    	    	
    	response.setTradeRegions(tradeRegions);
    	response.setTradeTypes(tradeTypes);
    	
    	return response;
    }
    
    /**
     * 모든 공통코드를 조회하여 그룹별로 분류
     * @return 그룹별로 분류된 공통코드 응답 DTO
     */
    public CommonCodeResponseDTO getAllCommonCodes() {
        
        // 1. DB에서 모든 공통코드 조회
        List<COMTNCD> allCodes = commonCodeMapper.selectAllCommonCodes();
        
        // 2. 응답 DTO 생성
        CommonCodeResponseDTO response = new CommonCodeResponseDTO();
        
        // 3. 연령대 코드 필터링 (comm_group_04)
        List<CodeItemDTO> ages = allCodes.stream()
            .filter(code -> "comm_group_04".equals(code.getCommonGroupCode()))
            .map(code -> new CodeItemDTO(code.getCommonCode(), code.getCommonCodeName()))
            .collect(Collectors.toList());
        response.setAges(ages);
        
        // 4. 성별 코드 필터링 (comm_group_03)
        List<CodeItemDTO> genders = allCodes.stream()
            .filter(code -> "comm_group_03".equals(code.getCommonGroupCode()))
            .map(code -> new CodeItemDTO(code.getCommonCode(), code.getCommonCodeName()))
            .collect(Collectors.toList());
        response.setGenders(genders);
        
        // 5. 장르 코드 필터링 (comm_group_07)
        List<CodeItemDTO> genres = allCodes.stream()
            .filter(code -> "comm_group_07".equals(code.getCommonGroupCode()))
            .map(code -> new CodeItemDTO(code.getCommonCode(), code.getCommonCodeName()))
            .collect(Collectors.toList());
        response.setGenres(genres);
        
        // ✨ 6. 포지션 코드 필터링 (comm_group_05) - 새로 추가!
        List<CodeItemDTO> positions = allCodes.stream()
            .filter(code -> "comm_group_05".equals(code.getCommonGroupCode()))
            .map(code -> new CodeItemDTO(code.getCommonCode(), code.getCommonCodeName()))
            .collect(Collectors.toList());
        response.setPositions(positions);
        
        // 7. 지역 코드 필터링 (comm_group_06)
        List<COMTNCD> regionCodes = allCodes.stream()
            .filter(code -> "comm_group_06".equals(code.getCommonGroupCode()))
            .collect(Collectors.toList());
        
        // 8. 시/도 코드 추출 (코드가 00으로 끝나는 것들)
        List<CodeItemDTO> provinces = regionCodes.stream()
            .filter(code -> code.getCommonCode().endsWith("00"))
            .map(code -> {
                String regionCode = code.getCommonCode().replace("region_cd_", "");
                return new CodeItemDTO(regionCode, code.getCommonCodeName());
            })
            .collect(Collectors.toList());
        response.setProvinces(provinces);
        
        // 9. 전체 지역 코드 (시/도 + 시/군/구 모두 포함)
        List<CodeItemDTO> allRegions = regionCodes.stream()
            .map(code -> {
                String regionCode = code.getCommonCode().replace("region_cd_", "");
                return new CodeItemDTO(regionCode, code.getCommonCodeName());
            })
            .collect(Collectors.toList());
        response.setAllRegions(allRegions);
        
        return response;
    }
}