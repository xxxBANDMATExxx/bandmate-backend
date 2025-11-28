package com.bandmate.band.converter;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.bandmate.band.dto.BandRecruitResponseDTO;
import com.bandmate.band.entity.BandRcrmtBbs;
import com.bandmate.band.mapper.BandMapper;
import com.bandmate.file.dto.FileResponseDTO;
import com.bandmate.file.service.FileService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 밴드 모집글 엔티티(Entity)와 응답 데이터 전송 객체(DTO)를 상호 변환하는 컨버터
 * BandService의 변환 로직의 응집도를 높이기 위해 분리되었습니다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BandRecruitConverter {

	private final BandMapper bandMapper;
	private final FileService fileService;

	/**
	 * 모집글 번호(ID)를 받아 상세 정보를 포함하는 응답 DTO로 변환합니다.
	 * * @param bandRcrmtPostNo 밴드 모집글 고유 번호
	 * @return BandRecruitResponseDTO 상세 정보 DTO
	 */
	public BandRecruitResponseDTO toResponseDTO(Long bandRcrmtPostNo) {
		
		// 1. 모집글 엔티티 조회 (DB 접근)
		BandRcrmtBbs recruit = bandMapper.getBandRecruitById(bandRcrmtPostNo);
		
		if (recruit == null) {
			log.warn("모집글을 찾을 수 없습니다: {}", bandRcrmtPostNo);
			// 서비스 계층에서 예외를 던지겠지만, 여기서는 null 체크만 합니다.
			return null; 
		}

		// 2. 포지션 목록 조회
		List<String> positions = bandMapper.getPositionsByRecruitId(bandRcrmtPostNo);

		// 3. 이미지 파일 목록 조회
		List<FileResponseDTO> images = fileService.getFilesByTarget(
			String.valueOf(bandRcrmtPostNo),
			"BANDRCRMTBBS"
		);
		
		// 4. 작성자 프로필 이미지 경로 생성
		String writerProfileImage = null;
		if (recruit.getWriterProfileImage() != null) {
			writerProfileImage = "/api/files/" + recruit.getWriterProfileImage();
		}
		
		// 5. 응답 DTO로 변환 및 빌더 패턴 사용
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
		
		// 밴드 관련 정보
		dto.setBandAreaCd(recruit.getBandAreaCd());
		dto.setBandGender(recruit.getBandGender());
		dto.setBandFoundedDate(recruit.getBandFoundedDate());
		dto.setBandProfileImage(recruit.getBandProfilePath()); // 이미 경로가 포함된 필드
		dto.setBandMemberCount(recruit.getBandMemberCount());
		dto.setBandGenres(recruit.getBandGenres());
		
		// 지역명 및 기타 정보
		dto.setRegionName(recruit.getRegionName());
		dto.setRegionFullName(recruit.getRegionFullName());
		dto.setRegDt(recruit.getFrstRegDt());
		dto.setImages(images);
		
		log.debug("모집글 {} 변환 완료. 조회수: {}", bandRcrmtPostNo, dto.getViewCount());
		
		return dto;
	}
	
	/**
	 * (추가) 목록 조회를 위한 엔티티 리스트를 DTO 리스트로 변환하는 오버로딩 메서드
	 * @param recruits 밴드 모집글 엔티티 리스트
	 * @return BandRecruitResponseDTO 리스트
	 */
	public List<BandRecruitResponseDTO> toResponseDTOList(List<BandRcrmtBbs> recruits) {
	    // 목록 조회에서는 N+1 문제를 피하기 위해 상세 조회(toResponseDTO)를 호출하지 않고
	    // 이미 JOIN으로 가져온 데이터만으로 DTO를 구성해야 합니다. (이 부분은 Mapper 쿼리 수정 후 사용 가능)
	    
	    return recruits.stream()
	            .map(recruit -> toResponseDTO(recruit.getBandRcrmtPostNo())) // 현재는 상세 조회 호출 (N+1 문제 발생 가능성 높음)
	            .collect(Collectors.toList());
	}
}