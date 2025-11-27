package com.bandmate.main.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bandmate.common.response.ApiResponse;
import com.bandmate.main.dto.MainPageResponseDTO;
import com.bandmate.main.service.MainService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 메인 페이지 컨트롤러
 */
@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/main")
public class MainController {

    private final MainService mainService;

    /**
     * 메인 페이지 전체 데이터 조회
     * GET /api/main
     */
    @GetMapping
    public ResponseEntity<ApiResponse<MainPageResponseDTO>> getMainPageData(
            HttpServletRequest request) {

        log.info("메인 페이지 데이터 조회 요청");

        MainPageResponseDTO data = mainService.getMainPageData();

        return ResponseEntity.ok(ApiResponse.success(data, request.getRequestURI()));
    }
}