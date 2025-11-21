package com.bandmate.band.controller;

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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bandmate.band.dto.BandJoinApplyRequestDTO;
import com.bandmate.band.dto.BandJoinApplyResponseDTO;
import com.bandmate.band.dto.BandRecruitRequestDTO;
import com.bandmate.band.dto.BandRecruitResponseDTO;
import com.bandmate.band.dto.BandRequestDTO;
import com.bandmate.band.dto.MyBandResponseDTO;
import com.bandmate.band.service.BandService;
import com.bandmate.common.response.ApiResponse;
import com.bandmate.security.model.CustomUserDetails;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

/**
 * 밴드 컨트롤러
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/band")
public class BandController {

    private final BandService bandService;

    // ============================================
    // 기존 밴드 생성 API
    // ============================================
    
    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<String>> createBand(
            @ModelAttribute BandRequestDTO dto,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        Long mbrId = userDetails.getMemberInfo().getMemberId();
        bandService.createBand(dto, mbrId);

        return ResponseEntity.ok(ApiResponse.success("밴드 생성 완료!", "/api/band/create"));
    }

    // ============================================
    // 내 밴드 목록 조회
    // ============================================
    
    @GetMapping("/my-master-bands")
    public ResponseEntity<ApiResponse<List<MyBandResponseDTO>>> getMyMasterBands(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        Long mbrId = userDetails.getMemberInfo().getMemberId();
        List<MyBandResponseDTO> bands = bandService.getMyMasterBands(mbrId);

        return ResponseEntity.ok(ApiResponse.success(bands, request.getRequestURI()));
    }
    /**
     * 내가 속한 모든 밴드 조회
     * GET /api/band/my-bands
     */
    @GetMapping("/my-bands")
    public ResponseEntity<ApiResponse<List<MyBandResponseDTO>>> getMyBands(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        Long mbrId = userDetails.getMemberInfo().getMemberId();
        List<MyBandResponseDTO> bands = bandService.getMyBands(mbrId);

        return ResponseEntity.ok(ApiResponse.success(bands, request.getRequestURI()));
    }
    
    
    // ============================================
    // 밴드 모집글 관련 API
    // ============================================
    
    @PostMapping(value = "/invite/write", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<BandRecruitResponseDTO>> createBandRecruit(
            @ModelAttribute BandRecruitRequestDTO dto,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        Long mbrId = userDetails.getMemberInfo().getMemberId();
        BandRecruitResponseDTO response = bandService.createBandRecruit(dto, mbrId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(response, request.getRequestURI()));
    }

    @GetMapping("/invite")
    public ResponseEntity<ApiResponse<List<BandRecruitResponseDTO>>> getBandRecruitList(
            @RequestParam(required = false) String genreCd,
            @RequestParam(required = false) String regionCd,
            @RequestParam(required = false) String positionCd,
            HttpServletRequest request) {

        List<BandRecruitResponseDTO> recruits = bandService.getBandRecruitList(genreCd, regionCd, positionCd);

        return ResponseEntity.ok(ApiResponse.success(recruits, request.getRequestURI()));
    }

    @GetMapping("/invite/post/{bandRcrmtPostNo}")
    public ResponseEntity<ApiResponse<BandRecruitResponseDTO>> getBandRecruit(
            @PathVariable Long bandRcrmtPostNo,
            HttpServletRequest request) {

        BandRecruitResponseDTO response = bandService.getBandRecruitById(bandRcrmtPostNo);

        return ResponseEntity.ok(ApiResponse.success(response, request.getRequestURI()));
    }

    @PutMapping(value = "/invite/post/{bandRcrmtPostNo}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<BandRecruitResponseDTO>> updateBandRecruit(
            @PathVariable Long bandRcrmtPostNo,
            @ModelAttribute BandRecruitRequestDTO dto,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        try {
            Long mbrId = userDetails.getMemberInfo().getMemberId();
            BandRecruitResponseDTO response = bandService.updateBandRecruit(bandRcrmtPostNo, dto, mbrId);

            return ResponseEntity.ok(ApiResponse.success(response, "모집글이 수정되었습니다."));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, e.getMessage(), request.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "수정 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }

    @DeleteMapping("/invite/post/{bandRcrmtPostNo}")
    public ResponseEntity<ApiResponse<Void>> deleteBandRecruit(
            @PathVariable Long bandRcrmtPostNo,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        try {
            Long mbrId = userDetails.getMemberInfo().getMemberId();
            bandService.deleteBandRecruit(bandRcrmtPostNo, mbrId);

            return ResponseEntity.ok(ApiResponse.success(null, "모집글이 삭제되었습니다."));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, e.getMessage(), request.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "삭제 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }

    // ============================================
    // 밴드 가입 신청 관련 API
    // ============================================
    
    /**
     * 밴드 가입 신청
     * POST /api/band/join/apply
     */
    @PostMapping("/join/apply")
    public ResponseEntity<ApiResponse<BandJoinApplyResponseDTO>> applyBandJoin(
            @RequestBody BandJoinApplyRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest httpRequest) {

        try {
            Long mbrId = userDetails.getMemberInfo().getMemberId();
            BandJoinApplyResponseDTO response = bandService.applyBandJoin(request, mbrId);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.created(response, httpRequest.getRequestURI()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, e.getMessage(), httpRequest.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "신청 실패: " + e.getMessage(), httpRequest.getRequestURI()));
        }
    }

    /**
     * 내 신청 내역 조회
     * GET /api/band/join/myApplications?status=join_stts_cd_01
     */
    @GetMapping("/join/myApplications")
    public ResponseEntity<ApiResponse<List<BandJoinApplyResponseDTO>>> getMyApplications(
            @RequestParam(required = false) String status,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        Long mbrId = userDetails.getMemberInfo().getMemberId();
        List<BandJoinApplyResponseDTO> applications = bandService.getMyApplications(mbrId, status);

        return ResponseEntity.ok(ApiResponse.success(applications, request.getRequestURI()));
    }

    /**
     * 신청 수정
     * PUT /api/band/join/apply/{bandJoinAplySn}
     */
    @PutMapping("/join/apply/{bandJoinAplySn}")
    public ResponseEntity<ApiResponse<BandJoinApplyResponseDTO>> updateBandJoinApply(
            @PathVariable Long bandJoinAplySn,
            @RequestBody BandJoinApplyRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest httpRequest) {

        try {
            Long mbrId = userDetails.getMemberInfo().getMemberId();
            BandJoinApplyResponseDTO response = bandService.updateBandJoinApply(bandJoinAplySn, request, mbrId);

            return ResponseEntity.ok(ApiResponse.success(response, "신청이 수정되었습니다."));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, e.getMessage(), httpRequest.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "수정 실패: " + e.getMessage(), httpRequest.getRequestURI()));
        }
    }

    /**
     * 신청 취소
     * POST /api/band/join/cancel/{bandJoinAplySn}
     */
    @PostMapping("/join/cancel/{bandJoinAplySn}")
    public ResponseEntity<ApiResponse<Void>> cancelBandJoinApply(
            @PathVariable Long bandJoinAplySn,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        try {
            Long mbrId = userDetails.getMemberInfo().getMemberId();
            bandService.cancelBandJoinApply(bandJoinAplySn, mbrId);

            return ResponseEntity.ok(ApiResponse.success(null, "신청이 취소되었습니다."));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, e.getMessage(), request.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "취소 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }
}