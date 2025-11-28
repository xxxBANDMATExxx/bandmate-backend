package com.bandmate.band.controller;

import java.util.List;
import java.util.Map;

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
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.bandmate.band.dto.BandJoinApplyRequestDTO;
import com.bandmate.band.dto.BandJoinApplyResponseDTO;
import com.bandmate.band.dto.BandRecruitRequestDTO;
import com.bandmate.band.dto.BandRecruitResponseDTO;
import com.bandmate.band.dto.BandRequestDTO;
import com.bandmate.band.dto.BandResponseDTO;
import com.bandmate.band.dto.BandScheduleDTO;
import com.bandmate.band.dto.MyBandResponseDTO;
import com.bandmate.band.entity.BandGallery;
import com.bandmate.band.entity.BandMember;
import com.bandmate.band.service.BandService;
import com.bandmate.common.response.ApiResponse;
import com.bandmate.member.entity.Member;
import com.bandmate.security.model.CustomUserDetails;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 밴드 컨트롤러
 */
@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/band")
public class BandController {

    private final BandService bandService;

    // ============================================
    // 기존 밴드 생성 API
    // ============================================

    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<String>> createBand( // create (등록)
            @ModelAttribute BandRequestDTO dto,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        Long mbrId = userDetails.getMemberInfo().getMemberId();
        bandService.createBand(dto, mbrId);

        return ResponseEntity.ok(ApiResponse.success("밴드 생성 완료!", "/api/band/create"));
    }

    @PostMapping(value = "/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<String>> editBand( // edit (수정)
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
    public ResponseEntity<ApiResponse<List<MyBandResponseDTO>>> getMyMasterBands( // get (조회)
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
    public ResponseEntity<ApiResponse<List<MyBandResponseDTO>>> getMyBands( // get (조회)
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
    public ResponseEntity<ApiResponse<BandRecruitResponseDTO>> createBandRecruit( // create (등록)
            @ModelAttribute BandRecruitRequestDTO dto,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        Long mbrId = userDetails.getMemberInfo().getMemberId();
        BandRecruitResponseDTO response = bandService.createBandRecruit(dto, mbrId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(response, request.getRequestURI()));
    }

    @GetMapping("/invite")
    public ResponseEntity<ApiResponse<List<BandRecruitResponseDTO>>> getBandRecruitList( // get (조회)
            @RequestParam(required = false) String genreCd,
            @RequestParam(required = false) String regionCd,
            @RequestParam(required = false) String positionCd,
            HttpServletRequest request) {

        List<BandRecruitResponseDTO> recruits = bandService.getBandRecruitList(genreCd, regionCd, positionCd);

        return ResponseEntity.ok(ApiResponse.success(recruits, request.getRequestURI()));
    }

    @GetMapping("/invite/post/{bandRcrmtPostNo}")
    public ResponseEntity<ApiResponse<BandRecruitResponseDTO>> getBandRecruit( // get (조회)
            @PathVariable Long bandRcrmtPostNo,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

    	Long mbrId = (userDetails != null) ? userDetails.getMemberInfo().getMemberId() : null;

        BandRecruitResponseDTO response = bandService.getBandRecruitById(bandRcrmtPostNo, mbrId);

        return ResponseEntity.ok(ApiResponse.success(response, request.getRequestURI()));
    }

    @PutMapping(value = "/invite/post/{bandRcrmtPostNo}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<BandRecruitResponseDTO>> editBandRecruit( // edit (수정)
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
    public ResponseEntity<ApiResponse<Void>> deleteBandRecruit( // delete (삭제)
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
    public ResponseEntity<ApiResponse<BandJoinApplyResponseDTO>> applyBandJoin( // apply (신청)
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
    public ResponseEntity<ApiResponse<List<BandJoinApplyResponseDTO>>> getMyApplications( // get (조회)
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
    public ResponseEntity<ApiResponse<BandJoinApplyResponseDTO>> editBandJoinApply( // edit (수정)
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
    public ResponseEntity<ApiResponse<Void>> cancelBandJoinApply( // cancel (취소)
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

    // ============================================
    // ✅ 신규: 신청자 목록 조회 (밴드마스터용)
    // ============================================

    /**
     * 특정 모집글의 신청자 목록 조회
     * GET /api/band/invite/post/{bandRcrmtPostNo}/applications
     */
    @GetMapping("/invite/post/{bandRcrmtPostNo}/applications")
    public ResponseEntity<ApiResponse<List<BandJoinApplyResponseDTO>>> getApplicationsByRecruitPost( // get (조회)
            @PathVariable Long bandRcrmtPostNo,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        try {
            Long mbrId = userDetails.getMemberInfo().getMemberId();
            List<BandJoinApplyResponseDTO> applications = bandService.getApplicationsByRecruitPost(bandRcrmtPostNo, mbrId);

            return ResponseEntity.ok(ApiResponse.success(applications, request.getRequestURI()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, e.getMessage(), request.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "조회 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }

    // ============================================
    // ✅ 신규: 신청 승인
    // ============================================

    /**
     * 신청 승인
     * POST /api/band/join/approve/{bandJoinAplySn}
     */
    @PostMapping("/join/approve/{bandJoinAplySn}")
    public ResponseEntity<ApiResponse<Void>> confirmBandJoinApply( // confirm (확인/승인)
            @PathVariable Long bandJoinAplySn,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        try {
            Long mbrId = userDetails.getMemberInfo().getMemberId();
            bandService.approveBandJoinApply(bandJoinAplySn, mbrId);

            return ResponseEntity.ok(ApiResponse.success(null, "신청이 승인되었습니다."));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, e.getMessage(), request.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "승인 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }

    // ============================================
    // ✅ 신규: 신청 거절
    // ============================================

    /**
     * 신청 거절
     * POST /api/band/join/reject/{bandJoinAplySn}
     */
    @PostMapping("/join/reject/{bandJoinAplySn}")
    public ResponseEntity<ApiResponse<Void>> rejectBandJoinApply( // reject (거절) - 'confirm'의 반대 개념으로 사용
            @PathVariable Long bandJoinAplySn,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        try {
            Long mbrId = userDetails.getMemberInfo().getMemberId();
            bandService.rejectBandJoinApply(bandJoinAplySn, mbrId);

            return ResponseEntity.ok(ApiResponse.success(null, "신청이 거절되었습니다."));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, e.getMessage(), request.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "거절 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }

    // ============================================
    // ✅ 신규: 모집 완료
    // ============================================

    /**
     * 모집 완료
     * POST /api/band/invite/post/{bandRcrmtPostNo}/complete
     */
    @PostMapping("/invite/post/{bandRcrmtPostNo}/complete")
    public ResponseEntity<ApiResponse<Void>> confirmBandRecruitComplete( // confirm (확인/완료)
            @PathVariable Long bandRcrmtPostNo,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        try {
            Long mbrId = userDetails.getMemberInfo().getMemberId();
            bandService.completeBandRecruit(bandRcrmtPostNo, mbrId);

            return ResponseEntity.ok(ApiResponse.success(null, "모집이 완료되었습니다."));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, e.getMessage(), request.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "모집 완료 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }

    // ============================================
    // ✅ 신규: 마스터 위임
    // ============================================

    /**
     * 마스터 위임
     * POST /api/band/{bandId}/delegate-master
     * Body: { "newMasterId": 123 }
     */
    @PostMapping("/{bandId}/delegate-master")
    public ResponseEntity<ApiResponse<Void>> transferMaster( // transfer (송수신/위임)
            @PathVariable Long bandId,
            @RequestBody Map<String, Long> requestBody,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        try {
            Long currentMasterId = userDetails.getMemberInfo().getMemberId();
            Long newMasterId = requestBody.get("newMasterId");

            if (newMasterId == null) {
                throw new IllegalArgumentException("새 마스터 ID를 입력해주세요.");
            }

            bandService.delegateMaster(bandId, currentMasterId, newMasterId);

            return ResponseEntity.ok(ApiResponse.success(null, "마스터 권한이 위임되었습니다."));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, e.getMessage(), request.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "위임 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }

    // ============================================
    // ✅ 신규: 밴드 메인 페이지 관련 API
    // ============================================

    /**
     * 밴드 상세 조회
     * GET /api/band/{bandId}
     */
    @GetMapping("/{bandId}")
    public ResponseEntity<ApiResponse<BandResponseDTO>> getBandDetail( // get (조회)
            @PathVariable Long bandId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        try {
            Long mbrId = userDetails.getMemberInfo().getMemberId();
            BandResponseDTO response = bandService.getBandDetail(bandId, mbrId);
            System.out.println("#########");
            System.out.println(response.toString());
            return ResponseEntity.ok(ApiResponse.success(response, request.getRequestURI()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, e.getMessage(), request.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "조회 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }


    /**
     * 밴드 멤버 목록 조회
     * GET /api/band/{bandId}/members
     */
    @GetMapping("/{bandId}/members")
    public ResponseEntity<ApiResponse<List<BandMember>>> getBandMembers( // get (조회)
            @PathVariable Long bandId,
            // ⭐ @AuthenticationPrincipal 제거
            HttpServletRequest request) {

        try {
            // ⭐ mbrId 파라미터 제거
            List<BandMember> members = bandService.getBandMembers(bandId);

            return ResponseEntity.ok(ApiResponse.success(members, request.getRequestURI()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, e.getMessage(), request.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "조회 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }

    /**
     * 활성 모집글 번호 조회
     * GET /api/band/{bandId}/recruit-post-id
     */
    @GetMapping("/{bandId}/recruit-post-id")
    public ResponseEntity<ApiResponse<Long>> getActiveRecruitPostId( // get (조회)
            @PathVariable Long bandId,
            HttpServletRequest request) {

        try {
            Long recruitPostId = bandService.getActiveRecruitPostId(bandId);

            return ResponseEntity.ok(ApiResponse.success(recruitPostId, request.getRequestURI()));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "조회 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }

    /**
     * 밴드 정보 수정
     */
    @PutMapping("/{bandId}")
    public ResponseEntity<?> editBandInfo( // edit (수정)
            @PathVariable Long bandId,
            @ModelAttribute BandRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails userDetails, // 👈 수정
            HttpServletRequest httpRequest
    ) {
        try {
            log.info("밴드 수정 요청 - bandId: {}, bandName: {}", bandId, request.getBandname());

            // 현재 로그인한 회원 정보 가져오기
            Long mbrId = userDetails.getMemberInfo().getMemberId(); // 👈 수정

            // 밴드 수정 권한 확인 (마스터인지)
            if (!bandService.isBandMaster(bandId, mbrId)) { // 👈 수정
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("밴드 수정 권한이 없습니다.");
            }

            // 밴드 수정
            bandService.updateBand(bandId, request, mbrId); // 👈 수정

            return ResponseEntity.ok().body("밴드 정보가 수정되었습니다.");

        } catch (Exception e) {
            log.error("밴드 수정 중 오류 발생", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("밴드 수정에 실패했습니다.");
        }
    }

    /**
     * 밴드 해체
     * DELETE /api/band/{bandId}
     */
    @DeleteMapping("/{bandId}")
    public ResponseEntity<ApiResponse<Void>> deleteBand( // delete (삭제)
            @PathVariable Long bandId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        try {
            Long mbrId = userDetails.getMemberInfo().getMemberId();
            bandService.deleteBand(bandId, mbrId);

            return ResponseEntity.ok(ApiResponse.success(null, "밴드가 해체되었습니다."));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, e.getMessage(), request.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "해체 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }

    /**
     * 밴드 탈퇴
     * DELETE /api/band/{bandId}/leave
     */
    @DeleteMapping("/{bandId}/leave")
    public ResponseEntity<ApiResponse<Void>> deleteBandMember( // delete (삭제/탈퇴)
            @PathVariable Long bandId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        try {
            Long mbrId = userDetails.getMemberInfo().getMemberId();
            bandService.leaveBand(bandId, mbrId);

            return ResponseEntity.ok(ApiResponse.success(null, "팀 탈퇴가 완료되었습니다."));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, e.getMessage(), request.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "탈퇴 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }

    /**
     * 밴드 일정 목록 조회
     * GET /api/band/{bandId}/schedules
     */
    @GetMapping("/{bandId}/schedules")
    public ResponseEntity<ApiResponse<List<BandScheduleDTO>>> getBandSchedules( // get (조회)
            @PathVariable Long bandId,
            HttpServletRequest request) {

        try {
            List<BandScheduleDTO> schedules = bandService.getBandSchedules(bandId);

            return ResponseEntity.ok(ApiResponse.success(schedules, request.getRequestURI()));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "조회 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }

    /**
     * 밴드 일정 추가
     * POST /api/band/{bandId}/schedules
     */
    @PostMapping("/{bandId}/schedules")
    public ResponseEntity<ApiResponse<BandScheduleDTO>> createBandSchedule( // create (등록)
            @PathVariable Long bandId,
            @RequestBody BandScheduleDTO scheduleDTO,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        try {
            Long mbrId = userDetails.getMemberInfo().getMemberId();
            BandScheduleDTO response = bandService.createBandSchedule(bandId, scheduleDTO, mbrId);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.created(response, request.getRequestURI()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, e.getMessage(), request.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "일정 추가 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }

    /**
     * 밴드 일정 수정
     * PUT /api/band/{bandId}/schedules/{scheduleId}
     */
    @PutMapping("/{bandId}/schedules/{scheduleId}")
    public ResponseEntity<ApiResponse<BandScheduleDTO>> editBandSchedule( // edit (수정)
            @PathVariable Long bandId,
            @PathVariable Long scheduleId,
            @RequestBody BandScheduleDTO scheduleDTO,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        try {
            Long mbrId = userDetails.getMemberInfo().getMemberId();
            BandScheduleDTO response = bandService.updateBandSchedule(bandId, scheduleId, scheduleDTO, mbrId);

            return ResponseEntity.ok(ApiResponse.success(response, "일정이 수정되었습니다."));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, e.getMessage(), request.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "일정 수정 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }

    /**
     * 밴드 일정 삭제
     * DELETE /api/band/{bandId}/schedules/{scheduleId}
     */
    @DeleteMapping("/{bandId}/schedules/{scheduleId}")
    public ResponseEntity<ApiResponse<Void>> deleteBandSchedule( // delete (삭제)
            @PathVariable Long bandId,
            @PathVariable Long scheduleId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        try {
            Long mbrId = userDetails.getMemberInfo().getMemberId();
            bandService.deleteBandSchedule(bandId, scheduleId, mbrId);

            return ResponseEntity.ok(ApiResponse.success(null, "일정이 삭제되었습니다."));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, e.getMessage(), request.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "일정 삭제 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }

    /**
     * 갤러리 사진추가
     * POST /api/band/{bandId}/gallery
     */
    @PostMapping("/{bandId}/gallery")
    public ResponseEntity<ApiResponse<?>> createBandGallery( // create (등록)
            @PathVariable(name = "bandId") Long bandId,
            @RequestParam(name = "content") String content,
            @RequestPart(name = "images") List<MultipartFile> images,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {
        Member memberInfo = userDetails.getMemberInfo();
        var createBandGallery = bandService.createBandGallery(bandId, memberInfo.getMemberId(), content, images);
        return  ResponseEntity.ok(ApiResponse.success(createBandGallery, "갤러리 사진업로드가 완료되었습니다."));
    }

    /**
     * 갤러리 조회
     * GET /api/band/{bandId}/gallery
     */
    @GetMapping("/{bandId}/gallery")
    public ResponseEntity<ApiResponse<?>> getBandGallery( // get (조회)
            @PathVariable(name = "bandId")  Long bandId,
            HttpServletRequest request) {

        try {
            // Service 계층을 통해 밴드 ID, 페이지 번호, 페이지 크기를 전달하여 갤러리 목록을 조회합니다.
            // BandService에 getBandGallery라는 메서드가 있다고 가정합니다.
            List<BandGallery> bandGalleryList = bandService.getBandGalleryByBandId(bandId);
            // 성공 응답 반환
            return ResponseEntity.ok(ApiResponse.success(bandGalleryList, request.getRequestURI()));

        } catch (IllegalArgumentException e) {
            // 유효하지 않은 bandId 등의 경우
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, e.getMessage(), request.getRequestURI()));
        } catch (Exception e) {
            // 기타 서버 오류
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "갤러리 조회 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }

    /**
     * 갤러리 삭제 (여러 개 일괄 삭제)
     * DELETE /api/band/{bandId}/gallery
     */
    @DeleteMapping("/{bandId}/gallery")
    public ResponseEntity<ApiResponse<Void>> deleteBandGallery( // delete (삭제)
            @PathVariable Long bandId,
            @RequestBody Map<String, List<Long>> requestBody,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest request) {

        try {
            Long mbrId = userDetails.getMemberInfo().getMemberId();
            List<Long> galleryIds = requestBody.get("galleryIds");

            if (galleryIds == null || galleryIds.isEmpty()) {
                throw new IllegalArgumentException("삭제할 갤러리를 선택해주세요.");
            }

            bandService.deleteBandGallery(bandId, galleryIds, mbrId);

            return ResponseEntity.ok(ApiResponse.success(null, "갤러리가 삭제되었습니다."));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, e.getMessage(), request.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(500, "삭제 실패: " + e.getMessage(), request.getRequestURI()));
        }
    }


}