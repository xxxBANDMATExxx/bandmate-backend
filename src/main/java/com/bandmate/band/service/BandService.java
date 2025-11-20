package com.bandmate.band.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bandmate.band.dto.BandRecruitRequestDTO;
import com.bandmate.band.dto.BandRecruitResponseDTO;
import com.bandmate.band.dto.BandRequestDTO;
import com.bandmate.band.dto.MyBandResponseDTO;
import com.bandmate.band.entity.Band;
import com.bandmate.band.entity.BandGenre;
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
 * 밴드 생성 및 모집글 관련 비즈니스 로직 처리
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
    
    /**
     * 밴드 생성
     * 4개 테이블에 데이터 저장: BAND, BANDMBR, BANDGENRE, COMTNFILE + COMTNFILEREL
     */
    public void createBand(BandRequestDTO dto, Long mbrId) {
        
        log.info("밴드 생성 시작 - 생성자 회원 ID: {}, 밴드명: {}", mbrId, dto.getBandname());
        
        // 1. BAND 테이블에 밴드 기본 정보 저장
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
        
        // 2. 밴드 대표 이미지 파일 저장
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
            log.info("밴드 대표 이미지 연결 완료 - bandId: {}, fileIdx: {}", bandId, rprsFileIdx);
        }
        
        // 3. BANDMBR 테이블에 생성자를 밴드 마스터로 등록
        BandMember bandMember = new BandMember();
        bandMember.setBandId(bandId);
        bandMember.setMbrId(mbrId);
        bandMember.setBandJbttlCd("band_jbttl_cd_01");
        bandMember.setJoinSttsCd("join_stts_cd_05");
        bandMember.setJoinYmd(LocalDate.now());
        
        bandMapper.insertBandMember(bandMember);
        log.info("밴드 멤버 등록 완료 - 밴드마스터: {}, 상태: 확정", mbrId);
        
        // 4. BANDGENRE 테이블에 장르 정보 저장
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
    // 내 밴드 목록 조회 (밴드마스터만)
    // ============================================================
    
    /**
     * 내가 밴드마스터로 있는 밴드 목록 조회
     */
    public List<MyBandResponseDTO> getMyMasterBands(Long mbrId) {
        log.info("내 밴드 목록 조회 시작 - mbrId: {}", mbrId);
        
        List<BandRcrmtBbs> bands = bandMapper.selectMyMasterBands(mbrId);
        
        List<MyBandResponseDTO> response = bands.stream()
            .map(band -> new MyBandResponseDTO(band.getBandId(), band.getBandName()))
            .collect(Collectors.toList());
        
        log.info("내 밴드 목록 조회 완료 - 밴드 수: {}", response.size());
        return response;
    }

    // ============================================================
    // 밴드 모집글 작성
    // ============================================================
    
    /**
     * 밴드 모집글 작성
     */
    public BandRecruitResponseDTO createBandRecruit(BandRecruitRequestDTO dto, Long mbrId) {
        
        log.info("밴드 모집글 작성 시작 - bandId: {}, mbrId: {}", dto.getBandId(), mbrId);
        
        // 1. 밴드 마스터 권한 확인
        boolean isMaster = bandMapper.checkBandMasterPermission(dto.getBandId(), mbrId);
        if (!isMaster) {
            throw new CustomException(ErrorCode.FORBIDDEN);
        }
        
        // 2. COMTNBBS 저장
        BandRcrmtBbs bandRcrmtBbs = new BandRcrmtBbs();
        bandRcrmtBbs.setPostTtl(dto.getTitle());
        bandRcrmtBbs.setPostCn(dto.getContent());
        bandRcrmtBbs.setWrtrMbrId(mbrId);
        
        bandMapper.insertComtnBbs(bandRcrmtBbs);
        Long postNo = bandRcrmtBbs.getPostNo();
        if (postNo == null) throw new CustomException(ErrorCode.DATABASE_ERROR);
        
        log.info("게시글 등록 완료 - postNo: {}", postNo);
        
        // 3. BANDRCRMTBBS 저장
        bandRcrmtBbs.setBandId(dto.getBandId());
        bandRcrmtBbs.setPrfBgngAgeCd(dto.getStartAge());
        bandRcrmtBbs.setPrfEndAgeCd(dto.getEndAge());
        bandRcrmtBbs.setAreaCd(dto.getRegionCd());
        bandRcrmtBbs.setSexdstnCd(dto.getGender());
        
        bandMapper.insertBandRcrmtBbs(bandRcrmtBbs);
        Long bandRcrmtPostNo = bandRcrmtBbs.getBandRcrmtPostNo();
        if (bandRcrmtPostNo == null) throw new CustomException(ErrorCode.DATABASE_ERROR);
        
        log.info("모집글 등록 완료 - bandRcrmtPostNo: {}", bandRcrmtPostNo);
        
        // 4. RCRMTPOSITIONBAND 저장
        if (dto.getPositions() != null && !dto.getPositions().isEmpty()) {
            for (String positionCd : dto.getPositions()) {
                RcrmtPosition position = new RcrmtPosition(positionCd, bandRcrmtPostNo);
                bandMapper.insertRcrmtPosition(position);
            }
            log.info("포지션 등록 완료 - 포지션 수: {}", dto.getPositions().size());
        }
        
        // 5. 이미지 저장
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
    
    /**
     * 밴드 모집글 목록 조회
     */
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
    
    /**
     * 밴드 모집글 상세 조회
     */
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
    
    /**
     * 밴드 모집글 수정
     */
    public BandRecruitResponseDTO updateBandRecruit(Long bandRcrmtPostNo, BandRecruitRequestDTO dto, Long mbrId) {
        
        log.info("밴드 모집글 수정 시작 - bandRcrmtPostNo: {}, mbrId: {}", bandRcrmtPostNo, mbrId);
        
        // 1. 기존 모집글 조회 및 권한 확인
        BandRcrmtBbs recruit = bandMapper.selectBandRecruitById(bandRcrmtPostNo);
        if (recruit == null) {
            throw new IllegalArgumentException("존재하지 않는 모집글입니다.");
        }
        
        if (!recruit.getWrtrMbrId().equals(mbrId)) {
            throw new IllegalArgumentException("본인의 게시글만 수정할 수 있습니다.");
        }
        
        // 2. 기존 이미지 삭제
        deleteExistingImages(bandRcrmtPostNo);
        
        // 3. COMTNBBS 수정
        recruit.setPostTtl(dto.getTitle());
        recruit.setPostCn(dto.getContent());
        bandMapper.updateComtnBbs(recruit);
        
        // 4. BANDRCRMTBBS 수정
        recruit.setPrfBgngAgeCd(dto.getStartAge());
        recruit.setPrfEndAgeCd(dto.getEndAge());
        recruit.setAreaCd(dto.getRegionCd());
        recruit.setSexdstnCd(dto.getGender());
        bandMapper.updateBandRcrmtBbs(recruit);
        
        // 5. 기존 포지션 삭제 후 재등록
        bandMapper.deleteRcrmtPositions(bandRcrmtPostNo);
        if (dto.getPositions() != null && !dto.getPositions().isEmpty()) {
            for (String positionCd : dto.getPositions()) {
                RcrmtPosition position = new RcrmtPosition(positionCd, bandRcrmtPostNo);
                bandMapper.insertRcrmtPosition(position);
            }
        }
        
        // 6. 새 이미지 저장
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
    
    /**
     * 밴드 모집글 삭제
     */
    public void deleteBandRecruit(Long bandRcrmtPostNo, Long mbrId) {
        
        log.info("밴드 모집글 삭제 시작 - bandRcrmtPostNo: {}, mbrId: {}", bandRcrmtPostNo, mbrId);
        
        // 1. 기존 모집글 조회 및 권한 확인
        BandRcrmtBbs recruit = bandMapper.selectBandRecruitById(bandRcrmtPostNo);
        if (recruit == null) {
            throw new IllegalArgumentException("존재하지 않는 모집글입니다.");
        }
        
        if (!recruit.getWrtrMbrId().equals(mbrId)) {
            throw new IllegalArgumentException("본인의 게시글만 삭제할 수 있습니다.");
        }
        
        // 2. 이미지 삭제
        deleteExistingImages(bandRcrmtPostNo);
        
        // 3. DB 삭제
        bandMapper.deleteRcrmtPositionsByPostNo(bandRcrmtPostNo);
        bandMapper.deleteBandRcrmtBbs(bandRcrmtPostNo);
        bandMapper.deleteComtnBbsByPostNo(recruit.getPostNo());
        
        log.info("밴드 모집글 삭제 완료 - bandRcrmtPostNo: {}", bandRcrmtPostNo);
    }

    // ============================================================
    // Private 헬퍼 메서드
    // ============================================================
    
    /**
     * 기존 이미지 삭제
     */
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

    /**
     * Entity → Response DTO 변환
     */
    private BandRecruitResponseDTO convertToResponseDTO(Long bandRcrmtPostNo) {
        // 1. BandRcrmtBbs 조회
        BandRcrmtBbs recruit = bandMapper.selectBandRecruitById(bandRcrmtPostNo);
        
        // 2. 포지션 조회
        List<String> positions = bandMapper.selectPositionsByRecruitId(bandRcrmtPostNo);
        
        // 3. 이미지 조회
        List<FileResponseDTO> images = fileService.getFilesByTarget(
            String.valueOf(bandRcrmtPostNo),
            "BANDRCRMTBBS"
        );
        
        // 4. 프로필 이미지 URL 변환
        String writerProfileImage = null;
        if (recruit.getWriterProfileImage() != null) {
            writerProfileImage = "/api/files/" + recruit.getWriterProfileImage();
        }
        
        String bandProfileImage = null;
        if (recruit.getBandProfileImage() != null) {
            bandProfileImage = "/api/files/" + recruit.getBandProfileImage();
        }
        
        // 5. DTO 생성 및 리턴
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
}