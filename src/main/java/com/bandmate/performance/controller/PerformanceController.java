package com.bandmate.performance.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bandmate.common.response.ApiResponse;
import com.bandmate.performance.dto.PerformanceRequestDTO;
import com.bandmate.performance.dto.PerformanceResponseDTO;
import com.bandmate.performance.service.PerformanceService;
import com.bandmate.security.model.CustomUserDetails;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/performance")
public class PerformanceController {

    private final PerformanceService performanceService;

    /**
     * 공연 안내 글 생성 POST
     */
    @PostMapping(value = "/write", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<PerformanceResponseDTO>> createPerformance(
            @ModelAttribute PerformanceRequestDTO requestDTO,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        Long memberId = userDetails.getMemberInfo().getMemberId();
        PerformanceResponseDTO responseDTO = performanceService.createPerformance(requestDTO, memberId);

        return ResponseEntity.status(201)
                .body(ApiResponse.created(responseDTO, request.getRequestURI()));
    }

    /**
     * 공연 안내 글 목록 조회 GET
     */
    @GetMapping("/list")
    public ResponseEntity<ApiResponse<List<PerformanceResponseDTO>>> getPerformanceList(
            @RequestParam(required = false) String genreCd,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String region,
            HttpServletRequest request) {
    	log.info("🔥 Controller 진입! region: {}", region);
        List<PerformanceResponseDTO> performances = performanceService.getPerformanceList(
                genreCd, startDate, endDate, status, region);
        log.info("🔥 조회 결과: {} 건", performances.size());
        return ResponseEntity.ok(ApiResponse.success(performances, request.getRequestURI()));
    }

    /**
     * 공연 안내 글 상세 조회 GET
     */
    @GetMapping("/{eventPostNo}")
    public ResponseEntity<ApiResponse<PerformanceResponseDTO>> getPerformance(
            @PathVariable Long eventPostNo,
            HttpServletRequest request) {

        PerformanceResponseDTO responseDTO = performanceService.getPerformanceById(eventPostNo);

        return ResponseEntity.ok(ApiResponse.success(responseDTO, request.getRequestURI()));
    }

    /**
     * 공연 안내 글 수정 PUT
     */
    @PutMapping(value = "/{eventPostNo}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<PerformanceResponseDTO>> updatePerformance(
            @PathVariable Long eventPostNo,
            @ModelAttribute PerformanceRequestDTO requestDTO,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        try {
            Long memberId = userDetails.getMemberInfo().getMemberId();
            PerformanceResponseDTO response = performanceService.updatePerformance(
                    eventPostNo, requestDTO, memberId);

            return ResponseEntity.ok(ApiResponse.success(response, "공연 안내 글이 수정되었습니다."));

        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, e.getMessage(), request.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "수정 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }

    /**
     * 공연 안내 글 삭제 DELETE
     */
    @DeleteMapping("/{eventPostNo}")
    public ResponseEntity<ApiResponse<Void>> deletePerformance(
            @PathVariable Long eventPostNo,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        try {
            Long memberId = userDetails.getMemberInfo().getMemberId();
            performanceService.deletePerformance(eventPostNo, memberId);

            return ResponseEntity.ok(ApiResponse.success(null, "공연 안내 글이 삭제되었습니다."));

        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, e.getMessage(), "/api/performance/" + eventPostNo));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "삭제 실패: " + e.getMessage(), "/api/performance/" + eventPostNo));
        }
    }
}