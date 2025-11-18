package com.bandmate.band.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.bandmate.band.dto.BandRecruitmentRequestDTO;
import com.bandmate.band.dto.BandRecruitmentResponseDTO;
import com.bandmate.band.service.BandRecruitmentService;
import com.bandmate.common.response.ApiResponse;
import com.bandmate.security.model.CustomUserDetails;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/band-invite")
public class BandRecruitmentController {

    private final BandRecruitmentService bandRecruitmentService;

    /**
     * 밴드 모집글 작성
     * POST /api/band-invite/write
     */
    @PostMapping(value = "/write", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<BandRecruitmentResponseDTO>> createBandRecruitment(
            @ModelAttribute BandRecruitmentRequestDTO requestDTO,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        try {
            Long memberId = userDetails.getMemberInfo().getMemberId();
            BandRecruitmentResponseDTO responseDTO = bandRecruitmentService.createBandRecruitment(requestDTO, memberId);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.created(responseDTO, request.getRequestURI()));

        } catch (IllegalStateException e) {
            // 권한 없음 (밴드 마스터 아님)
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error(403, e.getMessage(), request.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "작성 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }

    /**
     * 밴드 모집글 목록 조회
     * GET /api/band-invite
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<BandRecruitmentResponseDTO>>> getBandRecruitmentList(
            @RequestParam(required = false) String positionCd,
            @RequestParam(required = false) String regionCd,
            @RequestParam(required = false) String startAge,
            @RequestParam(required = false) String endAge,
            HttpServletRequest request) {

        List<BandRecruitmentResponseDTO> list = bandRecruitmentService.getBandRecruitmentList(
                positionCd, regionCd, startAge, endAge);

        return ResponseEntity.ok(ApiResponse.success(list, request.getRequestURI()));
    }

    /**
     * 밴드 모집글 상세 조회
     * GET /api/band-invite/{bandRcrmtPostNo}
     */
    @GetMapping("/{bandRcrmtPostNo}")
    public ResponseEntity<ApiResponse<BandRecruitmentResponseDTO>> getBandRecruitment(
            @PathVariable Long bandRcrmtPostNo,
            HttpServletRequest request) {

        try {
            BandRecruitmentResponseDTO responseDTO = bandRecruitmentService.getBandRecruitmentById(bandRcrmtPostNo);
            return ResponseEntity.ok(ApiResponse.success(responseDTO, request.getRequestURI()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(404, e.getMessage(), request.getRequestURI()));
        }
    }

    /**
     * 밴드 모집글 수정
     * PUT /api/band-invite/{bandRcrmtPostNo}
     */
    @PutMapping(value = "/{bandRcrmtPostNo}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<BandRecruitmentResponseDTO>> updateBandRecruitment(
            @PathVariable Long bandRcrmtPostNo,
            @ModelAttribute BandRecruitmentRequestDTO requestDTO,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        try {
            Long memberId = userDetails.getMemberInfo().getMemberId();
            BandRecruitmentResponseDTO response = bandRecruitmentService.updateBandRecruitment(
                    bandRcrmtPostNo, requestDTO, memberId);

            return ResponseEntity.ok(ApiResponse.success(response, "밴드 모집글이 수정되었습니다."));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(404, e.getMessage(), request.getRequestURI()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error(403, e.getMessage(), request.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "수정 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }

    /**
     * 밴드 모집글 삭제
     * DELETE /api/band-invite/{bandRcrmtPostNo}
     */
    @DeleteMapping("/{bandRcrmtPostNo}")
    public ResponseEntity<ApiResponse<Void>> deleteBandRecruitment(
            @PathVariable Long bandRcrmtPostNo,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        try {
            Long memberId = userDetails.getMemberInfo().getMemberId();
            bandRecruitmentService.deleteBandRecruitment(bandRcrmtPostNo, memberId);

            return ResponseEntity.ok(ApiResponse.success(null, "밴드 모집글이 삭제되었습니다."));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(404, e.getMessage(), request.getRequestURI()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error(403, e.getMessage(), request.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "삭제 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }
}