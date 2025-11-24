package com.bandmate.commoncode.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bandmate.common.response.ApiResponse;
import com.bandmate.commoncode.dto.CommonCodeResponseDTO;
import com.bandmate.commoncode.dto.enums.GroupCode;
import com.bandmate.commoncode.service.CommonCodeService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 공통코드 컨트롤러
 * 프론트엔드에 공통코드 데이터를 제공하는 API
 */
@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/common")
public class CommonCodeController {
    private final CommonCodeService commonCodeService;


    /**
     * 모든 공통코드 조회 API
     * GET /api/common/codes
     * 
     * @return 그룹별로 분류된 공통코드 (연령대, 성별, 장르, 지역 등)
     */
    @GetMapping("/codes")
    public ResponseEntity<CommonCodeResponseDTO> getAllCommonCodes() {
        
        // 서비스에서 공통코드 조회 및 분류
        CommonCodeResponseDTO response = commonCodeService.getAllCommonCodes();
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 그룹코드타입으로 공통코드 조회 API
     * @param request
     * @return
     */
    @GetMapping("/groups/{type}")
    public ResponseEntity<?> getCommonCodesByGroupCodeType( @PathVariable(name="type") String type,
    														HttpServletRequest request){
    	
    	String groupCode = GroupCode.getGroupCodeByName(type);
    	
    	
    	return ResponseEntity
				  .ok()
				  .body(ApiResponse.success(groupCode, request.getRequestURI()));
    }
    
    /**
     * 그룹코드타입으로 공통코드 조회 API
     * @param request
     * @return
     */
    @PostMapping("/groups")
    public ResponseEntity<?> getCommonCodesByGroupCodeTypeList(@RequestBody List<String> typeList,
    		HttpServletRequest request){
    	
    	List<String> groupCodeList = new ArrayList<>();
    	
    	for(String type : typeList) {    		
    		String groupCode = GroupCode.getGroupCodeByName(type);
    		groupCodeList.add(groupCode);
    	}
    	log.info("요청된 공통 코드 그룹: {}", typeList);
    	var codeList = commonCodeService.getCommonCodesByGroupCode(groupCodeList);
    	
    	return ResponseEntity
    			.ok()
    			.body(ApiResponse.success(codeList, request.getRequestURI()));
    }
}