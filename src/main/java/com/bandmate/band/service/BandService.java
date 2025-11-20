package com.bandmate.band.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bandmate.band.dto.BandJoinApplyRequestDTO;
import com.bandmate.band.dto.BandJoinApplyResponseDTO;
import com.bandmate.band.dto.BandRecruitRequestDTO;
import com.bandmate.band.dto.BandRecruitResponseDTO;
import com.bandmate.band.dto.BandRequestDTO;
import com.bandmate.band.dto.MyBandResponseDTO;
import com.bandmate.band.entity.Band;
import com.bandmate.band.entity.BandGenre;
import com.bandmate.band.entity.BandJoinAply;
import com.bandmate.band.entity.BandMember;
import com.bandmate.band.entity.BandRcrmtBbs;
import com.bandmate.band.entity.RcrmtPosition;
import com.bandmate.band.mapper.BandMapper;
import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
import com.bandmate.file.dto.FileResponseDTO;
import com.bandmate.file.service.FileService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 밴드 서비스
 */
@Slf4j
@Transactional
@RequiredArgsConstructor
@Service
public class BandService {

    private final BandMapper bandMapper;
    private final FileService fileService;

    // ============================================================
    // 기존 밴드 생성 로직 (유지)
    // ============================================================
    
    public void createBand(BandRequestDTO dto, Long mbrId) {
        log.info("밴드 생성 시작 - 생성자 회원 ID: {}, 밴드명: {}", mbrId, dto.getBandname());
        
        Band band = Band.builder()
            .bandNm(dto.getBandname())
            .areaCd(dto.getDistrict())
            .sexdstnCd(dto.getGender())
            .bandFndnYmd(LocalDate.parse(dto.getFormationDate()))
            .rprsFileIdx(null)
            .build();
        
        bandMapper.insertBand(band);
        Long bandId = band.getBandId();
        log.info("밴드 생성 완료 - bandId: {}", bandId);
        
        String rprsFileIdx = null;
        if (dto.getImage() != null && !dto.getImage().isEmpty()) {
            log.info("밴드 대표 이미지 업로드 시작 - bandId: {}", bandId);
            rprsFileIdx = fileService.saveFiles(
                dto.getImage(),
                String.valueOf(bandId),
                "BAND",
                "COMMON"
            );
            log.info("이미지 업로드 완료 - fileIdx: {}", rprsFileIdx);
            bandMapper.updateBandProfileImage(bandId, rprsFileIdx);
        }
        
        BandMember bandMember = new BandMember();
        bandMember.setBandId(bandId);
        bandMember.setMbrId(mbrId);
        bandMember.setBandJbttlCd("band_jbttl_cd_01");
        bandMember.setJoinSttsCd("join_stts_cd_05");
        bandMember.setJoinYmd(LocalDate.now());
        
        bandMapper.insertBandMember(bandMember);
        log.info("밴드 멤버 등록 완료 - 밴드마스터: {}", mbrId);
        
        List<String> genres = dto.getGenre();
        if (genres != null && !genres.isEmpty()) {
            for (String genreCode : genres) {
                BandGenre bandGenre = new BandGenre(bandId, genreCode);
                bandMapper.insertBandGenre(bandGenre);
            }
            log.info("밴드 장르 등록 완료 - 장르 수: {}", genres.size());
        }
        
        log.info("밴드 생성 전체 프로세스 완료 - bandId: {}", bandId);
    }

    // ============================================================
    // 내 밴드 목록 조회
    // ============================================================
    
    public List<MyBandResponseDTO> getMyMasterBands(Long mbrId) {
        log.info("내 밴드 목록 조회 시작 - mbrId: {}", mbrId);
        
        List<BandRcrmtBbs> bands = bandMapper.selectMyMasterBands(mbrId);
        
        List<MyBandResponseDTO> response = bands.stream()
            .map(band -> new MyBandResponseDTO(band.getBandId(), band.getBandName()))
            .collect(Collectors.toList());
        
        log.info("내 밴드 목록 조회 완료 - 밴드 수: {}", response.size());
        return response;
    }
    
    /**
     * 내가 속한 모든 밴드 조회 (마스터 + 일반 멤버)
     */
    public List<MyBandResponseDTO> getMyBands(Long mbrId) {
        log.info("내가 속한 밴드 목록 조회 시작 - mbrId: {}", mbrId);
        
        List<Band> bands = bandMapper.selectMyBands(mbrId);
        
        List<MyBandResponseDTO> response = bands.stream()
            .map(band -> MyBandResponseDTO.builder()
                .bandId(band.getBandId())
                .bandName(band.getBandNm())
                .bandProfileImage(band.getRprsFileIdx() != null 
                    ? "/api/files/" + band.getRprsFileIdx() 
                    : null)
                .memberCount(band.getMemberCount())
                .build())
            .collect(Collectors.toList());
        
        log.info("내가 속한 밴드 목록 조회 완료 - 밴드 수: {}", response.size());
        return response;
    }

    // ============================================================
    // 밴드 모집글 작성
    // ============================================================
    
    public BandRecruitResponseDTO createBandRecruit(BandRecruitRequestDTO dto, Long mbrId) {
        log.info("밴드 모집글 작성 시작 - bandId: {}, mbrId: {}", dto.getBandId(), mbrId);
        
        boolean isMaster = bandMapper.checkBandMasterPermission(dto.getBandId(), mbrId);
        if (!isMaster) {
            throw new CustomException(ErrorCode.FORBIDDEN);
        }
        
        BandRcrmtBbs bandRcrmtBbs = new BandRcrmtBbs();
        bandRcrmtBbs.setPostTtl(dto.getTitle());
        bandRcrmtBbs.setPostCn(dto.getContent());
        bandRcrmtBbs.setWrtrMbrId(mbrId);
        
        bandMapper.insertComtnBbs(bandRcrmtBbs);
        Long postNo = bandRcrmtBbs.getPostNo();
        if (postNo == null) throw new CustomException(ErrorCode.DATABASE_ERROR);
        
        log.info("게시글 등록 완료 - postNo: {}", postNo);
        
        bandRcrmtBbs.setBandId(dto.getBandId());
        bandRcrmtBbs.setPrfBgngAgeCd(dto.getStartAge());
        bandRcrmtBbs.setPrfEndAgeCd(dto.getEndAge());
        bandRcrmtBbs.setAreaCd(dto.getRegionCd());
        bandRcrmtBbs.setSexdstnCd(dto.getGender());
        
        bandMapper.insertBandRcrmtBbs(bandRcrmtBbs);
        Long bandRcrmtPostNo = bandRcrmtBbs.getBandRcrmtPostNo();
        if (bandRcrmtPostNo == null) throw new CustomException(ErrorCode.DATABASE_ERROR);
        
        log.info("모집글 등록 완료 - bandRcrmtPostNo: {}", bandRcrmtPostNo);
        
        if (dto.getPositions() != null && !dto.getPositions().isEmpty()) {
            for (String positionCd : dto.getPositions()) {
                RcrmtPosition position = new RcrmtPosition(positionCd, bandRcrmtPostNo);
                bandMapper.insertRcrmtPosition(position);
            }
            log.info("포지션 등록 완료 - 포지션 수: {}", dto.getPositions().size());
        }
        
        if (dto.getImages() != null && !dto.getImages().isEmpty()) {
            List<String> fileNos = fileService.saveFiles(
                dto.getImages(),
                String.valueOf(bandRcrmtPostNo),
                "BANDRCRMTBBS",
                "COMMON"
            );
            log.info("모집글 이미지 {}개 저장 완료", fileNos.size());
        }
        
        log.info("밴드 모집글 작성 완료 - bandRcrmtPostNo: {}", bandRcrmtPostNo);
        
        return convertToResponseDTO(bandRcrmtPostNo);
    }

    // ============================================================
    // 밴드 모집글 목록 조회
    // ============================================================
    
    public List<BandRecruitResponseDTO> getBandRecruitList(String genreCd, String regionCd, String positionCd) {
        log.info("모집글 목록 조회 시작 - genreCd: {}, regionCd: {}, positionCd: {}", genreCd, regionCd, positionCd);
        
        List<BandRcrmtBbs> recruits = bandMapper.selectBandRecruitList(genreCd, regionCd, positionCd);
        
        List<BandRecruitResponseDTO> response = recruits.stream()
            .map(recruit -> convertToResponseDTO(recruit.getBandRcrmtPostNo()))
            .collect(Collectors.toList());
        
        log.info("모집글 목록 조회 완료 - 목록 수: {}", response.size());
        return response;
    }

    // ============================================================
    // 밴드 모집글 상세 조회
    // ============================================================
    
    public BandRecruitResponseDTO getBandRecruitById(Long bandRcrmtPostNo) {
        log.info("모집글 상세 조회 시작 - bandRcrmtPostNo: {}", bandRcrmtPostNo);
        
        BandRcrmtBbs recruit = bandMapper.selectBandRecruitById(bandRcrmtPostNo);
        if (recruit == null) {
            throw new IllegalArgumentException("존재하지 않는 모집글입니다.");
        }
        
        return convertToResponseDTO(bandRcrmtPostNo);
    }

    // ============================================================
    // 밴드 모집글 수정
    // ============================================================
    
    public BandRecruitResponseDTO updateBandRecruit(Long bandRcrmtPostNo, BandRecruitRequestDTO dto, Long mbrId) {
        log.info("밴드 모집글 수정 시작 - bandRcrmtPostNo: {}, mbrId: {}", bandRcrmtPostNo, mbrId);
        
        BandRcrmtBbs recruit = bandMapper.selectBandRecruitById(bandRcrmtPostNo);
        if (recruit == null) {
            throw new IllegalArgumentException("존재하지 않는 모집글입니다.");
        }
        
        if (!recruit.getWrtrMbrId().equals(mbrId)) {
            throw new IllegalArgumentException("본인의 게시글만 수정할 수 있습니다.");
        }
        
        deleteExistingImages(bandRcrmtPostNo);
        
        recruit.setPostTtl(dto.getTitle());
        recruit.setPostCn(dto.getContent());
        bandMapper.updateComtnBbs(recruit);
        
        recruit.setPrfBgngAgeCd(dto.getStartAge());
        recruit.setPrfEndAgeCd(dto.getEndAge());
        recruit.setAreaCd(dto.getRegionCd());
        recruit.setSexdstnCd(dto.getGender());
        bandMapper.updateBandRcrmtBbs(recruit);
        
        bandMapper.deleteRcrmtPositions(bandRcrmtPostNo);
        if (dto.getPositions() != null && !dto.getPositions().isEmpty()) {
            for (String positionCd : dto.getPositions()) {
                RcrmtPosition position = new RcrmtPosition(positionCd, bandRcrmtPostNo);
                bandMapper.insertRcrmtPosition(position);
            }
        }
        
        if (dto.getImages() != null && !dto.getImages().isEmpty()) {
            List<String> fileNos = fileService.saveFiles(
                dto.getImages(),
                String.valueOf(bandRcrmtPostNo),
                "BANDRCRMTBBS",
                "COMMON"
            );
            log.info("모집글 이미지 {}개 저장 완료", fileNos.size());
        }
        
        log.info("밴드 모집글 수정 완료 - bandRcrmtPostNo: {}", bandRcrmtPostNo);
        
        return convertToResponseDTO(bandRcrmtPostNo);
    }

    // ============================================================
    // 밴드 모집글 삭제
    // ============================================================
    
    public void deleteBandRecruit(Long bandRcrmtPostNo, Long mbrId) {
        log.info("밴드 모집글 삭제 시작 - bandRcrmtPostNo: {}, mbrId: {}", bandRcrmtPostNo, mbrId);
        
        BandRcrmtBbs recruit = bandMapper.selectBandRecruitById(bandRcrmtPostNo);
        if (recruit == null) {
            throw new IllegalArgumentException("존재하지 않는 모집글입니다.");
        }
        
        if (!recruit.getWrtrMbrId().equals(mbrId)) {
            throw new IllegalArgumentException("본인의 게시글만 삭제할 수 있습니다.");
        }
        
        deleteExistingImages(bandRcrmtPostNo);
        
        bandMapper.deleteRcrmtPositionsByPostNo(bandRcrmtPostNo);
        bandMapper.deleteBandRcrmtBbs(bandRcrmtPostNo);
        bandMapper.deleteComtnBbsByPostNo(recruit.getPostNo());
        
        log.info("밴드 모집글 삭제 완료 - bandRcrmtPostNo: {}", bandRcrmtPostNo);
    }

    // ============================================================
    // ✅ 밴드 가입 신청 관련 로직 (수정)
    // ============================================================
    
    /**
     * 밴드 가입 신청
     * ✅ 추가: 중복 신청 체크 (Service + DB 이중 방어)
     */
    public BandJoinApplyResponseDTO applyBandJoin(BandJoinApplyRequestDTO request, Long mbrId) {
        log.info("밴드 가입 신청 시작 - mbrId: {}, postNo: {}", mbrId, request.getBandRcrmtPostNo());
        
        // 1. 모집글 존재 확인
        BandRcrmtBbs recruit = bandMapper.selectBandRecruitById(request.getBandRcrmtPostNo());
        if (recruit == null) {
            throw new IllegalArgumentException("존재하지 않는 모집글입니다.");
        }
        
        // ✅ 2. 중복 신청 체크 (Service 레벨)
        boolean isDuplicate = bandMapper.checkDuplicateApply(request.getBandRcrmtPostNo(), mbrId);
        if (isDuplicate) {
            log.warn("중복 신청 시도 - mbrId: {}, postNo: {}", mbrId, request.getBandRcrmtPostNo());
            throw new IllegalArgumentException("이미 신청한 모집글입니다.");
        }
        
        // 3. 신청 엔티티 생성
        BandJoinAply apply = BandJoinAply.builder()
            .bandRcrmtPostNo(request.getBandRcrmtPostNo())
            .mbrId(mbrId)
            .appliedPositionCd(request.getAppliedPositionCd())
            .bandJoinAplyCn(request.getMessage())
            .build();
        
        // ✅ 4. 신청 처리 (DB Unique 제약조건으로 이중 방어)
        try {
            bandMapper.insertBandJoinApply(apply);
            Long bandJoinAplySn = apply.getBandJoinAplySn();
            
            log.info("밴드 가입 신청 완료 - bandJoinAplySn: {}", bandJoinAplySn);
            
            return convertToJoinApplyResponse(bandJoinAplySn);
            
        } catch (DuplicateKeyException e) {
            // DB Unique 제약조건 위반 시 (동시 요청 방어)
            log.error("중복 신청 - DB 제약조건 위반: mbrId={}, postNo={}", mbrId, request.getBandRcrmtPostNo());
            throw new IllegalArgumentException("이미 신청한 모집글입니다.");
        }
    }
    
    /**
     * 내 신청 내역 조회
     */
    public List<BandJoinApplyResponseDTO> getMyApplications(Long mbrId, String status) {
        log.info("내 신청 내역 조회 시작 - mbrId: {}, status: {}", mbrId, status);
        
        List<BandJoinAply> applications = bandMapper.selectMyApplications(mbrId, status);
        
        List<BandJoinApplyResponseDTO> response = applications.stream()
            .map(app -> convertToJoinApplyResponse(app.getBandJoinAplySn()))
            .collect(Collectors.toList());
        
        log.info("내 신청 내역 조회 완료 - 신청 수: {}", response.size());
        return response;
    }
    
    /**
     * 신청 수정
     */
    public BandJoinApplyResponseDTO updateBandJoinApply(Long bandJoinAplySn, BandJoinApplyRequestDTO request, Long mbrId) {
        log.info("밴드 가입 신청 수정 시작 - bandJoinAplySn: {}", bandJoinAplySn);
        
        BandJoinAply apply = bandMapper.selectBandJoinApplyById(bandJoinAplySn);
        if (apply == null) {
            throw new IllegalArgumentException("존재하지 않는 신청입니다.");
        }
        
        if (!apply.getMbrId().equals(mbrId)) {
            throw new IllegalArgumentException("본인의 신청만 수정할 수 있습니다.");
        }
        
        if (!"join_stts_cd_01".equals(apply.getJoinSttsCd())) {
            throw new IllegalArgumentException("신청 상태에서만 수정할 수 있습니다.");
        }
        
        apply.setAppliedPositionCd(request.getAppliedPositionCd());
        apply.setBandJoinAplyCn(request.getMessage());
        
        bandMapper.updateBandJoinApply(apply);
        
        log.info("밴드 가입 신청 수정 완료 - bandJoinAplySn: {}", bandJoinAplySn);
        
        return convertToJoinApplyResponse(bandJoinAplySn);
    }
    
    /**
     * 신청 취소
     */
    public void cancelBandJoinApply(Long bandJoinAplySn, Long mbrId) {
        log.info("밴드 가입 신청 취소 시작 - bandJoinAplySn: {}", bandJoinAplySn);
        
        BandJoinAply apply = bandMapper.selectBandJoinApplyById(bandJoinAplySn);
        if (apply == null) {
            throw new IllegalArgumentException("존재하지 않는 신청입니다.");
        }
        
        if (!apply.getMbrId().equals(mbrId)) {
            throw new IllegalArgumentException("본인의 신청만 취소할 수 있습니다.");
        }
        
        if (!"join_stts_cd_01".equals(apply.getJoinSttsCd())) {
            throw new IllegalArgumentException("신청 상태에서만 취소할 수 있습니다.");
        }
        
        bandMapper.cancelBandJoinApply(bandJoinAplySn);
        
        log.info("밴드 가입 신청 취소 완료 - bandJoinAplySn: {}", bandJoinAplySn);
    }

    // ============================================================
    // Private 헬퍼 메서드
    // ============================================================
    
    private void deleteExistingImages(Long bandRcrmtPostNo) {
        try {
            fileService.deleteFilesByTarget(
                String.valueOf(bandRcrmtPostNo),
                "BANDRCRMTBBS"
            );
            log.info("모집글 {}의 이미지 삭제 완료", bandRcrmtPostNo);
        } catch (Exception e) {
            log.error("모집글 {}의 이미지 삭제 실패: {}", bandRcrmtPostNo, e.getMessage());
        }
    }

    private BandRecruitResponseDTO convertToResponseDTO(Long bandRcrmtPostNo) {
        BandRcrmtBbs recruit = bandMapper.selectBandRecruitById(bandRcrmtPostNo);
        List<String> positions = bandMapper.selectPositionsByRecruitId(bandRcrmtPostNo);
        List<FileResponseDTO> images = fileService.getFilesByTarget(
            String.valueOf(bandRcrmtPostNo),
            "BANDRCRMTBBS"
        );
        
        String writerProfileImage = null;
        if (recruit.getWriterProfileImage() != null) {
            writerProfileImage = "/api/files/" + recruit.getWriterProfileImage();
        }
        
        String bandProfileImage = null;
        if (recruit.getBandProfileImage() != null) {
            bandProfileImage = "/api/files/" + recruit.getBandProfileImage();
        }
        
        BandRecruitResponseDTO dto = new BandRecruitResponseDTO();
        dto.setBandRcrmtPostNo(recruit.getBandRcrmtPostNo());
        dto.setBandId(recruit.getBandId());
        dto.setBandName(recruit.getBandName());
        dto.setPostNo(recruit.getPostNo());
        dto.setTitle(recruit.getPostTtl());
        dto.setContent(recruit.getPostCn());
        dto.setPositions(positions);
        dto.setStartAge(recruit.getPrfBgngAgeCd());
        dto.setEndAge(recruit.getPrfEndAgeCd());
        dto.setGender(recruit.getSexdstnCd());
        dto.setRegionCd(recruit.getAreaCd());
        dto.setWriterMbrId(recruit.getWrtrMbrId());
        dto.setWriterNickname(recruit.getWriterNickname());
        dto.setWriterProfileImage(writerProfileImage);
        dto.setBandAreaCd(recruit.getBandAreaCd());
        dto.setBandGender(recruit.getBandGender());
        dto.setBandFoundedDate(recruit.getBandFoundedDate());
        dto.setBandProfileImage(bandProfileImage);
        dto.setBandMemberCount(recruit.getBandMemberCount());
        dto.setBandGenres(recruit.getBandGenres());
        dto.setRegionName(recruit.getRegionName());
        dto.setRegionFullName(recruit.getRegionFullName());
        dto.setRegDt(recruit.getFrstRegDt());
        dto.setImages(images);
        
        return dto;
    }
    
    private BandJoinApplyResponseDTO convertToJoinApplyResponse(Long bandJoinAplySn) {
        BandJoinAply apply = bandMapper.selectBandJoinApplyById(bandJoinAplySn);
        
        String bandProfileImage = null;
        if (apply.getBandProfileImage() != null) {
            bandProfileImage = "/api/files/" + apply.getBandProfileImage();
        }
        
        BandJoinApplyResponseDTO response = new BandJoinApplyResponseDTO();
        response.setBandJoinAplySn(apply.getBandJoinAplySn());
        response.setBandRcrmtPostNo(apply.getBandRcrmtPostNo());
        response.setBandId(apply.getBandId());
        response.setBandName(apply.getBandName());
        response.setBandProfileImage(bandProfileImage);
        response.setAppliedPositionCd(apply.getAppliedPositionCd());
        response.setAppliedPosition(apply.getAppliedPosition());
        response.setMessage(apply.getBandJoinAplyCn());
        response.setJoinSttsCd(apply.getJoinSttsCd());
        response.setJoinStatus(apply.getJoinStatus());
        response.setApplyDate(apply.getBandJoinAplyYmd());
        
        return response;
    }
}