package com.bandmate.commoncode.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bandmate.commoncode.dto.CommonCodeResponseDTO;
import com.bandmate.commoncode.service.CommonCodeService;

import lombok.RequiredArgsConstructor;

/**
 * 공통코드 컨트롤러
 * 프론트엔드에 공통코드 데이터를 제공하는 API
 */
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
}