package com.bandmate.band.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.bandmate.band.dto.BandJoinApplyRequestDTO;
import com.bandmate.band.dto.BandJoinApplyResponseDTO;
import com.bandmate.band.dto.BandRecruitRequestDTO;
import com.bandmate.band.dto.BandRecruitResponseDTO;
import com.bandmate.band.dto.BandRequestDTO;
import com.bandmate.band.dto.BandResponseDTO;
import com.bandmate.band.dto.BandScheduleDTO;
import com.bandmate.band.dto.MyBandResponseDTO;
import com.bandmate.band.entity.Band;
import com.bandmate.band.entity.BandGallery;
import com.bandmate.band.entity.BandGenre;
import com.bandmate.band.entity.BandJoinAply;
import com.bandmate.band.entity.BandMember;
import com.bandmate.band.entity.BandRcrmtBbs;
import com.bandmate.band.entity.BandSchedule;
import com.bandmate.band.entity.RcrmtPosition;
import com.bandmate.band.mapper.BandMapper;
import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
import com.bandmate.file.dto.FileResponseDTO;
import com.bandmate.file.entity.ComtnFile;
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
	// 기존 밴드 생성 로직 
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
		bandMember.setBandJbttlCd("band_jbttl_cd_01"); // 밴드 마스터
		bandMember.setJoinSttsCd("join_stts_cd_02"); 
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
	// 기존 밴드 수정 로직
	// ============================================================
	/**
	 * 밴드 정보 수정
	 */
	@Transactional
	public void updateBand(Long bandId, BandRequestDTO dto, Long mbrId) {
	    log.info("밴드 수정 시작 - bandId: {}, 수정자 회원 ID: {}, 밴드명: {}", bandId, mbrId, dto.getBandname());

	    // 1. 기본 밴드 정보 업데이트
	    Band band = Band.builder()
	        .bandId(bandId)  // 👈 bandId 추가!
	        .bandNm(dto.getBandname())
	        .areaCd(dto.getDistrict())
	        .sexdstnCd(dto.getGender())
	        .bandFndnYmd(LocalDate.parse(dto.getFormationDate()))
	        .build();
	    
	    bandMapper.updateBand(band);
	    log.info("밴드 기본 정보 수정 완료 - bandId: {}", bandId);

	 // 2. 이미지 업데이트 (새 이미지가 있는 경우)
	    if (dto.getImage() != null && !dto.getImage().isEmpty()) {
	        log.info("밴드 대표 이미지 업로드 시작 - bandId: {}", bandId);
	        
	        // ✅ 1단계: 기존 파일 ID 저장
	        String oldFileIdx = bandMapper.getBandImageFileIdx(bandId);
	        
	        // ✅ 2단계: 새 이미지 업로드
	        String rprsFileIdx = fileService.saveFiles(
	            dto.getImage(),
	            String.valueOf(bandId),
	            "BAND",
	            "COMMON"
	        );
	        log.info("이미지 업로드 완료 - fileIdx: {}", rprsFileIdx);
	        
	        // ✅ 3단계: RPRS_FILE_IDX를 새 파일로 업데이트 (참조 해제)
	        bandMapper.updateBandProfileImage(bandId, rprsFileIdx);
	        
	        // ✅ 4단계: 기존 이미지 삭제 (이제 참조 없음)
	        if (oldFileIdx != null) {
	            try {
	            	fileService.deleteFileById(oldFileIdx);
	                log.info("기존 밴드 이미지 삭제 완료 - bandId: {}", bandId);
	            } catch (Exception e) {
	                log.warn("기존 이미지 삭제 실패 (계속 진행) - bandId: {}, error: {}", bandId, e.getMessage());
	            }
	        }
	    }

	    // 3. 장르 정보 수정 (기존 삭제 후 재등록)
	    bandMapper.deleteBandGenres(bandId);
	    
	    List<String> genres = dto.getGenre();
	    if (genres != null && !genres.isEmpty()) {
	        for (String genreCode : genres) {
	            BandGenre bandGenre = new BandGenre(bandId, genreCode);
	            bandMapper.insertBandGenre(bandGenre);
	        }
	        log.info("밴드 장르 수정 완료 - 장르 수: {}", genres.size());
	    }

	    log.info("밴드 수정 전체 프로세스 완료 - bandId: {}", bandId);
	}

	/**
	 * 밴드 마스터 권한 확인 (새로 추가)
	 */
	public boolean isBandMaster(Long bandId, Long mbrId) {
	    return bandMapper.checkBandMasterPermission(bandId, mbrId);
	}

	// ============================================================
	// 내 밴드 목록 조회
	// ============================================================
	
	public List<MyBandResponseDTO> getMyMasterBands(Long mbrId) {
		log.info("내 밴드 목록 조회 시작 - mbrId: {}", mbrId);
		
		List<BandRcrmtBbs> bands = bandMapper.getMyMasterBands(mbrId);
		
		List<MyBandResponseDTO> response = bands.stream()
			.map(band -> new MyBandResponseDTO(band.getBandId(), band.getBandName()))
			.collect(Collectors.toList());
		
		log.info("내 밴드 목록 조회 완료 - 밴드 수: {}", response.size());
		return response;
	}
	
	public List<MyBandResponseDTO> getMyBands(Long mbrId) {
	    log.info("내가 속한 밴드 목록 조회 시작 - mbrId: {}", mbrId);
	    
	    List<Band> bands = bandMapper.getMyBands(mbrId);
	    
	    List<MyBandResponseDTO> response = bands.stream()
	        .map(band -> MyBandResponseDTO.builder()
	            .bandId(band.getBandId())
	            .bandName(band.getBandNm())
	            .bandProfileImage(band.getRprsFileIdx())      // fileIdx (참고용)
	            .bandProfilePath(band.getRprsFilePath())      // ⭐ filePath 사용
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
		
		List<BandRcrmtBbs> recruits = bandMapper.getBandRecruitList(genreCd, regionCd, positionCd);
		
		List<BandRecruitResponseDTO> response = recruits.stream()
			.map(recruit -> convertToResponseDTO(recruit.getBandRcrmtPostNo()))
			.collect(Collectors.toList());
		
		log.info("모집글 목록 조회 완료 - 목록 수: {}", response.size());
		return response;
	}

	// ============================================================
	// 밴드 모집글 상세 조회
	// ============================================================
	
	public BandRecruitResponseDTO getBandRecruitById(Long bandRcrmtPostNo, Long mbrId) {
	    log.info("모집글 상세 조회 시작 - bandRcrmtPostNo: {}, mbrId: {}", bandRcrmtPostNo, mbrId);
	    
	    BandRcrmtBbs recruit = bandMapper.getBandRecruitById(bandRcrmtPostNo);
	    if (recruit == null) {
	        throw new IllegalArgumentException("존재하지 않는 모집글입니다.");
	    }
	    
	    // ✅ 조회수 증가 로직 (실패해도 조회는 계속 진행)
	    try {
	        increaseViewCount(recruit.getPostNo(), mbrId);
	    } catch (Exception e) {
	        log.error("조회수 증가 실패 - postNo: {}, mbrId: {}, error: {}", 
	                  recruit.getPostNo(), mbrId, e.getMessage());
	        // 조회수 증가 실패해도 게시글 조회는 성공
	    }
	    
	    
	    return convertToResponseDTO(bandRcrmtPostNo);
	}

	/**
	 * 조회수 증가 처리
	 * - 하루 1회만 증가 (자정 기준)
	 * - 로그인 사용자만 처리
	 */
	private void increaseViewCount(Long postNo, Long mbrId) {
	    log.info("===== 조회수 증가 시작 =====");
	    log.info("postNo: {}, mbrId: {}", postNo, mbrId);
	    
	    if (mbrId == null || mbrId <= 0) {
	        log.debug("비로그인 사용자 - 조회수 미증가");
	        return;
	    }
	    
	    // 1. 조회 기록 등록 시도 (INSERT IGNORE)
	    int insertResult = bandMapper.insertReadLog(postNo, mbrId);
	    log.info("INSERT 결과: {}", insertResult);
	    
	    // 2. 신규 등록 성공 시에만 조회수 증가
	    if (insertResult > 0) {
	        bandMapper.increaseViewCount(postNo);
	        log.info("✅ 조회수 증가 완료 - postNo: {}, mbrId: {}", postNo, mbrId);
	    } else {
	        log.info("❌ 이미 조회한 게시글 - postNo: {}, mbrId: {}", postNo, mbrId);
	    }
	    
	    log.info("===== 조회수 증가 종료 =====");
	}
	
	
	// ============================================================
	// 밴드 모집글 수정
	// ============================================================
	
	public BandRecruitResponseDTO updateBandRecruit(Long bandRcrmtPostNo, BandRecruitRequestDTO dto, Long mbrId) {
		log.info("밴드 모집글 수정 시작 - bandRcrmtPostNo: {}, mbrId: {}", bandRcrmtPostNo, mbrId);
		
		BandRcrmtBbs recruit = bandMapper.getBandRecruitById(bandRcrmtPostNo);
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
		
		BandRcrmtBbs recruit = bandMapper.getBandRecruitById(bandRcrmtPostNo);
		if (recruit == null) {
			throw new IllegalArgumentException("존재하지 않는 모집글입니다.");
		}
		
		if (!recruit.getWrtrMbrId().equals(mbrId)) {
			throw new IllegalArgumentException("본인의 게시글만 삭제할 수 있습니다.");
		}
		
//		deleteExistingImages(bandRcrmtPostNo);
//		
//		bandMapper.deleteRcrmtPositionsByPostNo(bandRcrmtPostNo);
//		bandMapper.deleteBandRcrmtBbs(bandRcrmtPostNo);
//		bandMapper.deleteComtnBbsByPostNo(recruit.getPostNo());
		
		bandMapper.deactivateBandRcrmtBbs(bandRcrmtPostNo);
		
		log.info("밴드 모집글 삭제 완료 - bandRcrmtPostNo: {}", bandRcrmtPostNo);
	}

	// ============================================================
	// 밴드 가입 신청 관련 로직
	// ============================================================
	
	public BandJoinApplyResponseDTO applyBandJoin(BandJoinApplyRequestDTO request, Long mbrId) {
		log.info("밴드 가입 신청 시작 - mbrId: {}, postNo: {}", mbrId, request.getBandRcrmtPostNo());
		
		BandRcrmtBbs recruit = bandMapper.getBandRecruitById(request.getBandRcrmtPostNo());
		if (recruit == null) {
			throw new IllegalArgumentException("존재하지 않는 모집글입니다.");
		}
		
		// ✅ 1. 밴드 멤버 체크 (최우선)
		if (bandMapper.checkIfAlreadyMember(request.getBandRcrmtPostNo(), mbrId)) {
		    throw new IllegalArgumentException("이미 가입된 밴드입니다.");
		}

		// ✅ 2. 대기 중인 신청만 체크
		if (bandMapper.checkPendingApply(request.getBandRcrmtPostNo(), mbrId)) {
		    throw new IllegalArgumentException("이미 신청 대기 중입니다.");
		}
		
		BandJoinAply apply = BandJoinAply.builder()
			.bandRcrmtPostNo(request.getBandRcrmtPostNo())
			.mbrId(mbrId)
			.appliedPositionCd(request.getAppliedPositionCd())
			.bandJoinAplyCn(request.getMessage())
			.build();
		
		try {
			bandMapper.insertBandJoinApply(apply);
			Long bandJoinAplySn = apply.getBandJoinAplySn();
			
			log.info("밴드 가입 신청 완료 - bandJoinAplySn: {}", bandJoinAplySn);
			
			return convertToJoinApplyResponse(bandJoinAplySn);
			
		} catch (DuplicateKeyException e) {
			log.error("중복 신청 - DB 제약조건 위반: mbrId={}, postNo={}", mbrId, request.getBandRcrmtPostNo());
			throw new IllegalArgumentException("이미 신청한 모집글입니다.");
		}
	}
	
	public List<BandJoinApplyResponseDTO> getMyApplications(Long mbrId, String status) {
		log.info("내 신청 내역 조회 시작 - mbrId: {}, status: {}", mbrId, status);
		
		List<BandJoinAply> applications = bandMapper.getMyApplications(mbrId, status);
		
		List<BandJoinApplyResponseDTO> response = applications.stream()
			.map(app -> convertToJoinApplyResponse(app.getBandJoinAplySn()))
			.collect(Collectors.toList());
		
		log.info("내 신청 내역 조회 완료 - 신청 수: {}", response.size());
		return response;
	}
	
	public BandJoinApplyResponseDTO updateBandJoinApply(Long bandJoinAplySn, BandJoinApplyRequestDTO request, Long mbrId) {
		log.info("밴드 가입 신청 수정 시작 - bandJoinAplySn: {}", bandJoinAplySn);
		
		BandJoinAply apply = bandMapper.getBandJoinApplyById(bandJoinAplySn);
		if (apply == null) {
			throw new IllegalArgumentException("존재하지 않는 신청입니다.");
		}
		
		if (bandMapper.checkIfAlreadyMember(request.getBandRcrmtPostNo(), mbrId)) {
	        throw new IllegalArgumentException("이미 가입된 밴드입니다.");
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
	
	public void cancelBandJoinApply(Long bandJoinAplySn, Long mbrId) {
		log.info("밴드 가입 신청 취소 시작 - bandJoinAplySn: {}", bandJoinAplySn);
		
		BandJoinAply apply = bandMapper.getBandJoinApplyById(bandJoinAplySn);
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
	// ✅ 신규: 신청자 목록 조회 (밴드마스터용)
	// ============================================================
	
	public List<BandJoinApplyResponseDTO> getApplicationsByRecruitPost(Long bandRcrmtPostNo, Long mbrId) {
		log.info("신청자 목록 조회 시작 - bandRcrmtPostNo: {}, mbrId: {}", bandRcrmtPostNo, mbrId);
		
		BandRcrmtBbs recruit = bandMapper.getBandRecruitById(bandRcrmtPostNo);
		if (recruit == null) {
			throw new IllegalArgumentException("존재하지 않는 모집글입니다.");
		}
		
		boolean isMaster = bandMapper.checkBandMasterPermission(recruit.getBandId(), mbrId);
		if (!isMaster) {
			throw new CustomException(ErrorCode.FORBIDDEN);
		}
		
		List<BandJoinAply> applications = bandMapper.getApplicationsByRecruitPost(bandRcrmtPostNo);
		
		List<BandJoinApplyResponseDTO> response = applications.stream()
			.map(app -> {
				BandJoinApplyResponseDTO dto = new BandJoinApplyResponseDTO();
				dto.setBandJoinAplySn(app.getBandJoinAplySn());
				dto.setBandRcrmtPostNo(app.getBandRcrmtPostNo());
				dto.setBandId(recruit.getBandId());
				dto.setBandName(recruit.getBandName());
				dto.setAppliedPositionCd(app.getAppliedPositionCd());
				dto.setAppliedPosition(app.getAppliedPosition());
				dto.setMessage(app.getBandJoinAplyCn());
				dto.setJoinSttsCd(app.getJoinSttsCd());
				dto.setJoinStatus(app.getJoinStatus());
				dto.setApplyDate(app.getBandJoinAplyYmd());
				
				dto.setMemberNickname(app.getMemberNickname());
				dto.setMemberProfileImage(app.getMemberProfileImage() != null 
					? "/api/files/" + app.getMemberProfileImage() 
					: null);
				
				return dto;
			})
			.collect(Collectors.toList());
		
		log.info("신청자 목록 조회 완료 - 신청자 수: {}", response.size());
		return response;
	}
	
	// ============================================================
	// ✅ 신규: 신청 승인 처리
	// ============================================================
	
	@Transactional
	public void approveBandJoinApply(Long bandJoinAplySn, Long mbrId) {
		log.info("신청 승인 시작 - bandJoinAplySn: {}, mbrId: {}", bandJoinAplySn, mbrId);
		
		BandJoinAply apply = bandMapper.getBandJoinApplyById(bandJoinAplySn);
		if (apply == null) {
			throw new IllegalArgumentException("존재하지 않는 신청입니다.");
		}
		
		BandRcrmtBbs recruit = bandMapper.getBandRecruitById(apply.getBandRcrmtPostNo());
		if (recruit == null) {
			throw new IllegalArgumentException("존재하지 않는 모집글입니다.");
		}
		
		boolean isMaster = bandMapper.checkBandMasterPermission(recruit.getBandId(), mbrId);
		if (!isMaster) {
			throw new CustomException(ErrorCode.FORBIDDEN);
		}
		
		if (!"join_stts_cd_01".equals(apply.getJoinSttsCd())) {
			throw new IllegalArgumentException("신청 상태가 아닙니다.");
		}
		
		bandMapper.approveBandJoinApply(bandJoinAplySn);
		
		BandMember bandMember = new BandMember();
		bandMember.setBandId(recruit.getBandId());
		bandMember.setMbrId(apply.getMbrId());
		bandMember.setBandJbttlCd("band_jbttl_cd_02");
		bandMember.setJoinSttsCd("join_stts_cd_02");
		bandMember.setJoinYmd(LocalDate.now());
		
		bandMapper.insertBandMember(bandMember);
		
		log.info("신청 승인 완료 - 밴드 멤버 추가: bandId={}, mbrId={}", recruit.getBandId(), apply.getMbrId());
	}
	
	// ============================================================
	// ✅ 신규: 신청 거절 처리
	// ============================================================
	
	public void rejectBandJoinApply(Long bandJoinAplySn, Long mbrId) {
		log.info("신청 거절 시작 - bandJoinAplySn: {}, mbrId: {}", bandJoinAplySn, mbrId);
		
		BandJoinAply apply = bandMapper.getBandJoinApplyById(bandJoinAplySn);
		if (apply == null) {
			throw new IllegalArgumentException("존재하지 않는 신청입니다.");
		}
		
		BandRcrmtBbs recruit = bandMapper.getBandRecruitById(apply.getBandRcrmtPostNo());
		if (recruit == null) {
			throw new IllegalArgumentException("존재하지 않는 모집글입니다.");
		}
		
		boolean isMaster = bandMapper.checkBandMasterPermission(recruit.getBandId(), mbrId);
		if (!isMaster) {
			throw new CustomException(ErrorCode.FORBIDDEN);
		}
		
		if (!"join_stts_cd_01".equals(apply.getJoinSttsCd())) {
			throw new IllegalArgumentException("신청 상태가 아닙니다.");
		}
		
		bandMapper.rejectBandJoinApply(bandJoinAplySn);
		
		log.info("신청 거절 완료 - bandJoinAplySn: {}", bandJoinAplySn);
	}
	
	// ============================================================
	// ✅ 신규: 모집글 완료 처리
	// ============================================================
	
	public void completeBandRecruit(Long bandRcrmtPostNo, Long mbrId) {
		log.info("모집 완료 처리 시작 - bandRcrmtPostNo: {}, mbrId: {}", bandRcrmtPostNo, mbrId);
		
		BandRcrmtBbs recruit = bandMapper.getBandRecruitById(bandRcrmtPostNo);
		if (recruit == null) {
			throw new IllegalArgumentException("존재하지 않는 모집글입니다.");
		}
		
		if (!recruit.getWrtrMbrId().equals(mbrId)) {
			throw new IllegalArgumentException("본인의 게시글만 모집 완료할 수 있습니다.");
		}
		
		bandMapper.completeBandRecruit(bandRcrmtPostNo);
		
		log.info("모집 완료 처리 완료 - bandRcrmtPostNo: {}", bandRcrmtPostNo);
	}
	
	// ============================================================
	// ✅ 신규: 마스터 위임
	// ============================================================
	
	@Transactional
	public void delegateMaster(Long bandId, Long currentMasterId, Long newMasterId) {
		log.info("마스터 위임 시작 - bandId: {}, current: {}, new: {}", bandId, currentMasterId, newMasterId);
		
		boolean isMaster = bandMapper.checkBandMasterPermission(bandId, currentMasterId);
		if (!isMaster) {
			throw new CustomException(ErrorCode.FORBIDDEN);
		}
		
		bandMapper.delegateMaster(bandId, currentMasterId, newMasterId);
		
		log.info("마스터 위임 완료 - bandId: {}", bandId);
	}

	// ============================================================
	// ✅ 신규: 밴드 메인 페이지 관련 로직
	// ============================================================
	
	public BandResponseDTO getBandDetail(Long bandId, Long mbrId) {
		log.info("밴드 상세 조회 시작 - bandId: {}, mbrId: {}", bandId, mbrId);
		
		Band band = bandMapper.getBandDetail(bandId, mbrId);
		if (band == null) {
			throw new IllegalArgumentException("존재하지 않는 밴드입니다.");
		}
		
		List<String> genreCodes = bandMapper.getBandGenreCodes(bandId);
		
		String genreNames = genreCodes.stream()
			.map(code -> code)
			.collect(Collectors.joining("/"));
		
		Integer averageAge = bandMapper.getBandAverageAge(bandId);
		
		String profileImageUrl = null;
		if (band.getRprsFileIdx() != null) {
			profileImageUrl = "/api/files/" + band.getRprsFileIdx();
		}
		
		BandResponseDTO response = BandResponseDTO.builder()
			.bandId(band.getBandId())
			.bandNm(band.getBandNm())
			.areaCd(band.getAreaCd())
			.areaName(band.getAreaName())
			.sexdstnCd(band.getSexdstnCd())
			.genderName(band.getGenderName())
			.bandFndnYmd(band.getBandFndnYmd())
			.rprsFileIdx(band.getRprsFileIdx())
			.bandProfileImage(band.getRprsFilePath())
			.memberCount(band.getMemberCount())
			.averageAge(averageAge)
			.genres(genreCodes)
			.genreNames(genreNames)
			.isMaster(band.getIsMaster())
			.isMember(band.getIsMember()) 
			.build();
		
		log.info("밴드 상세 조회 완료 - bandId: {}, isMaster: {}", bandId, response.getIsMaster());
		return response;
	}
	
	/**
	 * 밴드 멤버 목록 조회 (권한 체크 제거)
	 */
	public List<BandMember> getBandMembers(Long bandId) {  // ⭐ mbrId 파라미터 제거
	    log.info("밴드 멤버 목록 조회 시작 - bandId: {}", bandId);
	    
	    // ❌ 권한 체크 제거
	    // boolean isMaster = bandMapper.checkBandMasterPermission(bandId, mbrId);
	    // if (!isMaster) {
	    //     throw new CustomException(ErrorCode.FORBIDDEN);
	    // }
	    
	    List<BandMember> members = bandMapper.getBandMembers(bandId);
	    
	    log.info("밴드 멤버 목록 조회 완료 - 멤버 수: {}", members.size());
	    return members;
	}
	
	public Long getActiveRecruitPostId(Long bandId) {
		log.info("활성 모집글 번호 조회 시작 - bandId: {}", bandId);
		
		Long recruitPostId = bandMapper.getActiveRecruitPostId(bandId);
		
		if (recruitPostId == null) {
			log.info("활성 모집글 없음 - bandId: {}", bandId);
		} else {
			log.info("활성 모집글 번호 조회 완료 - bandId: {}, recruitPostId: {}", bandId, recruitPostId);
		}
		
		return recruitPostId;
	}
	
	@Transactional
	public void deleteBand(Long bandId, Long mbrId) {
		log.info("밴드 해체 시작 - bandId: {}, mbrId: {}", bandId, mbrId);
		
		boolean isMaster = bandMapper.checkBandMasterPermission(bandId, mbrId);
		if (!isMaster) {
			throw new CustomException(ErrorCode.FORBIDDEN);
		}
		
		Band band = bandMapper.getBandDetail(bandId, mbrId);
		if (band == null) {
			throw new IllegalArgumentException("존재하지 않는 밴드입니다.");
		}
		
		bandMapper.deleteBandMembers(bandId);
		log.info("밴드 멤버 삭제 완료 - bandId: {}", bandId);
		
		bandMapper.deleteBandGenres(bandId);
		log.info("밴드 장르 삭제 완료 - bandId: {}", bandId);
		
		bandMapper.deleteBand(bandId);
		log.info("밴드 삭제 완료 - bandId: {}", bandId);
		
		if (band.getRprsFileIdx() != null) {
			try {
				fileService.deleteFilesByTarget(
					String.valueOf(bandId),
					"BAND"
				);
				log.info("밴드 프로필 이미지 삭제 완료 - bandId: {}", bandId);
			} catch (Exception e) {
				log.error("밴드 프로필 이미지 삭제 실패 - bandId: {}, error: {}", bandId, e.getMessage());
			}
		}
		
		log.info("밴드 해체 전체 프로세스 완료 - bandId: {}", bandId);
	}
	
	/**
	 * 밴드 탈퇴
	 */
	@Transactional
	public void leaveBand(Long bandId, Long mbrId) {
	    log.info("밴드 탈퇴 시작 - bandId: {}, mbrId: {}", bandId, mbrId);
	    
	    // 마스터는 탈퇴 불가
	    boolean isMaster = bandMapper.checkBandMasterPermission(bandId, mbrId);
	    if (isMaster) {
	        throw new IllegalArgumentException("마스터는 탈퇴할 수 없습니다. 먼저 마스터를 위임해주세요.");
	    }
	    
	    // 멤버 삭제
	    bandMapper.deleteBandMemberByMbrId(bandId, mbrId);
	    
	    log.info("밴드 탈퇴 완료 - bandId: {}, mbrId: {}", bandId, mbrId);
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
		BandRcrmtBbs recruit = bandMapper.getBandRecruitById(bandRcrmtPostNo);
		
		log.info("📌 recruit.getInqCnt(): {}", recruit.getInqCnt());
		
		List<String> positions = bandMapper.getPositionsByRecruitId(bandRcrmtPostNo);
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
		dto.setViewCount(recruit.getInqCnt());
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
		dto.setBandProfileImage(recruit.getBandProfilePath());
		dto.setBandMemberCount(recruit.getBandMemberCount());
		dto.setBandGenres(recruit.getBandGenres());
		dto.setRegionName(recruit.getRegionName());
		dto.setRegionFullName(recruit.getRegionFullName());
		dto.setRegDt(recruit.getFrstRegDt());
		dto.setImages(images);
		
		 log.info("📌 dto.getViewCount(): {}", dto.getViewCount());
		 
		return dto;
	}
	
	private BandJoinApplyResponseDTO convertToJoinApplyResponse(Long bandJoinAplySn) {
	    BandJoinAply apply = bandMapper.getBandJoinApplyById(bandJoinAplySn);
	    
	    BandJoinApplyResponseDTO response = new BandJoinApplyResponseDTO();
	    response.setBandJoinAplySn(apply.getBandJoinAplySn());
	    response.setBandRcrmtPostNo(apply.getBandRcrmtPostNo());
	    response.setBandId(apply.getBandId());
	    response.setBandName(apply.getBandName());
	    response.setBandProfileImage(apply.getBandProfileImage());  // fileIdx
	    response.setBandProfilePath(apply.getBandProfilePath());    // ⭐ filePath 추가
	    response.setAppliedPositionCd(apply.getAppliedPositionCd());
	    response.setAppliedPosition(apply.getAppliedPosition());
	    response.setMessage(apply.getBandJoinAplyCn());
	    response.setJoinSttsCd(apply.getJoinSttsCd());
	    response.setJoinStatus(apply.getJoinStatus());
	    response.setApplyDate(apply.getBandJoinAplyYmd());
	    
	    response.setMemberNickname(apply.getMemberNickname());
	    response.setMemberProfileImage(apply.getMemberProfileImage() != null 
	        ? "/api/files/" + apply.getMemberProfileImage() 
	        : null);
	    
	    return response;
	}
	
	/**
	 * 밴드 일정 목록 조회
	 * @param bandId 밴드 ID
	 * @return 일정 목록
	 */
	public List<BandScheduleDTO> getBandSchedules(Long bandId) {
	    
	    List<BandSchedule> schedules = bandMapper.getBandSchedules(bandId);
	    
	    return schedules.stream()
	            .map(schedule -> BandScheduleDTO.builder()
	                .bandSchdlSn(schedule.getBandSchdlSn())   // 일정 ID
	                .bandId(schedule.getBandId())             // 밴드 ID
	                .schdlNm(schedule.getSchdlNm())           // 일정 제목
	                .schdlCn(schedule.getSchdlCn())           // 일정 내용
	                .schdlYmd(schedule.getSchdlYmd())         // 일정 날짜 (YYYY-MM-DD)
	                .schdlEndYmd(schedule.getSchdlEndYmd())         // 일정 날짜 (YYYY-MM-DD)	                
	                .schdlBgngTm(schedule.getSchdlBgngTm())   // 시작 시간 (HH:mm)
	                .schdlEndTm(schedule.getSchdlEndTm())     // 종료 시간 (HH:mm)
	                .colorCd(schedule.getColorCd())
	                .build())
	            .collect(Collectors.toList());
	}
	
	@Transactional
	public BandScheduleDTO createBandSchedule(Long bandId, BandScheduleDTO scheduleDTO, Long mbrId) {
	    log.info("일정 추가 시작 - bandId: {}, mbrId: {}", bandId, mbrId);
	    
	    // ✅ 밴드 멤버 확인 (마스터 → 멤버로 변경)
	    if (!bandMapper.checkBandMember(bandId, mbrId)) {
	        throw new IllegalArgumentException("밴드 멤버만 일정을 추가할 수 있습니다.");
	    }
	    
	    scheduleDTO.setBandId(bandId);
	    bandMapper.insertBandSchedule(scheduleDTO);
	    
	    log.info("일정 추가 완료 - scheduleId: {}", scheduleDTO.getBandSchdlSn());
	    return scheduleDTO;
	}

	@Transactional
	public BandScheduleDTO updateBandSchedule(Long bandId, Long scheduleId, BandScheduleDTO scheduleDTO, Long mbrId) {
	    log.info("일정 수정 시작 - bandId: {}, scheduleId: {}, mbrId: {}", bandId, scheduleId, mbrId);
	    
	    // ✅ 밴드 멤버 확인 (마스터 → 멤버로 변경)
	    if (!bandMapper.checkBandMember(bandId, mbrId)) {
	        throw new IllegalArgumentException("밴드 멤버만 일정을 수정할 수 있습니다.");
	    }
	    
	    // 일정 존재 확인
	    BandScheduleDTO existingSchedule = bandMapper.getBandScheduleById(scheduleId);
	    if (existingSchedule == null || !existingSchedule.getBandId().equals(bandId)) {
	        throw new IllegalArgumentException("존재하지 않는 일정이거나 해당 밴드의 일정이 아닙니다.");
	    }
	    
	    // 일정 수정
	    scheduleDTO.setBandSchdlSn(scheduleId);
	    scheduleDTO.setBandId(bandId);
	    bandMapper.updateBandSchedule(scheduleDTO);
	    
	    log.info("일정 수정 완료 - scheduleId: {}", scheduleId);
	    return scheduleDTO;
	}
	@Transactional
	public void deleteBandSchedule(Long bandId, Long scheduleId, Long mbrId) {
	    log.info("일정 삭제 시작 - bandId: {}, scheduleId: {}, mbrId: {}", bandId, scheduleId, mbrId);
	    
	    // ✅ 밴드 멤버 확인 (마스터 → 멤버로 변경)
	    if (!bandMapper.checkBandMember(bandId, mbrId)) {
	        throw new IllegalArgumentException("밴드 멤버만 일정을 수정할 수 있습니다.");
	    }
	    
	    // 일정 존재 확인
	    BandScheduleDTO existingSchedule = bandMapper.getBandScheduleById(scheduleId);
	    if (existingSchedule == null || !existingSchedule.getBandId().equals(bandId)) {
	        throw new IllegalArgumentException("존재하지 않는 일정이거나 해당 밴드의 일정이 아닙니다.");
	    }
	    
	    // 일정 삭제
	    bandMapper.deleteBandSchedule(scheduleId);
	    
	    log.info("일정 삭제 완료 - scheduleId: {}", scheduleId);
	}
	
	// ============================================================
	// 밴드 갤러리
	// ============================================================
	

	@Transactional
	public BandGallery createBandGallery(Long bandId, Long memberId, String content, List<MultipartFile> images) {
		// 2. 밴드 갤러리 insert
		BandGallery bandGallery = new BandGallery();
		bandGallery.setBandId(bandId);
		bandGallery.setGalleryCn(content);
		bandGallery.setWrtrMbrId(memberId);
		
		bandMapper.insertBandGallery(bandGallery);
		
		log.info("insert 후 bandGallery 상태값: {}", bandGallery);
		
		List<ComtnFile> fileList = fileService.saveFiles(images, bandGallery.getBandGallerySn(), "BANDGALLERY", "GALLERY");
		
		bandGallery.setImageList(fileList);
		
		return bandGallery;
	
	}

	public List<BandGallery> getBandGalleryByBandId(Long bandId) {
		return bandMapper.getBandGalleryInfoByBandId(bandId);
	}
	
	/**
	 * 갤러리 삭제
	 * - 밴드마스터 또는 작성자만 삭제 가능
	 */
	@Transactional
	public void deleteBandGallery(Long bandId, List<Long> galleryIds, Long mbrId) {
	    log.info("갤러리 삭제 시작 - bandId: {}, mbrId: {}, galleryIds: {}", bandId, mbrId, galleryIds);
	    
	    // 1. 밴드 존재 여부 확인
	    Band band = bandMapper.getBandDetail(bandId, mbrId);
	    if (band == null) {
	        throw new IllegalArgumentException("존재하지 않는 밴드입니다.");
	    }

	    // 2. 밴드 멤버 여부 확인
	    if (!bandMapper.checkBandMember(bandId, mbrId)) {
	        throw new IllegalArgumentException("밴드 멤버만 삭제할 수 있습니다.");
	    }

	    boolean isMaster = bandMapper.checkBandMasterPermission(bandId, mbrId);

	    // 3. 각 갤러리 삭제 처리
	    for (Long gallerySn : galleryIds) {
	        BandGallery gallery = bandMapper.selectBandGalleryById(gallerySn);
	        
	        if (gallery == null) {
	            log.warn("갤러리를 찾을 수 없습니다: gallerySn={}", gallerySn);
	            continue;
	        }
	        
	        // 해당 갤러리가 이 밴드의 것인지 확인
	        if (!gallery.getBandId().equals(bandId)) {
	            throw new IllegalArgumentException("해당 밴드의 갤러리가 아닙니다.");
	        }

	        // 권한 체크: 마스터가 아니고 작성자도 아니면 삭제 불가
	        if (!isMaster && !gallery.getWrtrMbrId().equals(mbrId)) {
	            throw new IllegalArgumentException("삭제 권한이 없습니다.");
	        }

	        // 4. 갤러리와 연결된 파일 삭제
	        try {
	            fileService.deleteFilesByTarget(
	                String.valueOf(gallerySn),
	                "BANDGALLERY"
	            );
	            log.info("갤러리 파일 삭제 완료 - gallerySn: {}", gallerySn);
	        } catch (Exception e) {
	            log.error("갤러리 파일 삭제 실패 - gallerySn: {}, error: {}", gallerySn, e.getMessage());
	        }

	        // 5. 갤러리 삭제
	        int deleted = bandMapper.deleteBandGallery(gallerySn);
	        if (deleted == 0) {
	            throw new RuntimeException("갤러리 삭제에 실패했습니다.");
	        }

	        log.info("갤러리 삭제 완료 - gallerySn: {}, mbrId: {}", gallerySn, mbrId);
	    }
	    
	    log.info("갤러리 삭제 전체 프로세스 완료 - bandId: {}, 삭제된 갤러리 수: {}", bandId, galleryIds.size());
	}
	
	
	
}