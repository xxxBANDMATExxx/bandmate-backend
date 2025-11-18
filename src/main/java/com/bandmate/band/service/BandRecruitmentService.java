package com.bandmate.band.service;

import com.bandmate.band.dto.BandRecruitmentRequestDTO;
import com.bandmate.band.dto.BandRecruitmentResponseDTO;
import com.bandmate.band.entity.BandRecruitment;
import com.bandmate.band.mapper.BandRecruitmentMapper;
import com.bandmate.commoncode.entity.ComtnBbs;
import com.bandmate.commoncode.mapper.ComtnBbsMapper;
import com.bandmate.file.dto.FileResponseDTO;
import com.bandmate.file.service.FileService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class BandRecruitmentService {

    private final BandRecruitmentMapper bandRecruitmentMapper;
    private final ComtnBbsMapper comtnBbsMapper;
    private final FileService fileService;
    
    

    /**
     * 🎯 밴드 모집글 작성
     */
    public BandRecruitmentResponseDTO createBandRecruitment(
            BandRecruitmentRequestDTO requestDTO, 
            Long memberId) {
        
        // 1️⃣ 권한 체크: 밴드마스터인지 확인
        boolean isMaster = bandRecruitmentMapper.isBandMaster(memberId, requestDTO.getBandId());
        if (!isMaster) {
            throw new IllegalStateException("밴드 마스터만 모집글을 작성할 수 있습니다.");
        }

        // 2️⃣ COMTNBBS 테이블에 게시글 등록
        ComtnBbs comtnBbs = ComtnBbs.builder()
                .postTtl(requestDTO.getTitle())
                .postCn(requestDTO.getContent())
                .wrtrMbrId(memberId)
                .bbsSeCd("bbs_se_cd_01")
                .build();
        
        comtnBbsMapper.insertComtnBbs(comtnBbs);
        Long postNo = comtnBbs.getPostNo();

        // 3️⃣ BANDRCRMTBBS 테이블에 모집글 정보 등록
        BandRecruitment bandRecruitment = BandRecruitment.builder()
                .bandId(requestDTO.getBandId())
                .postNo(postNo)
                .prfBgngAgeCd(requestDTO.getStartAge())
                .prfEndAgeCd(requestDTO.getEndAge())
                .areaCd(requestDTO.getRegionCd())
                .useYn("Y")
                .build();
        
        bandRecruitmentMapper.insertBandRecruitment(bandRecruitment);
        Long bandRcrmtPostNo = bandRecruitment.getBandRcrmtPostNo();

        // 4️⃣ 포지션 정보 등록 (RCRMTPOSITIONBAND)
        if (requestDTO.getPositions() != null && !requestDTO.getPositions().isEmpty()) {
            for (String positionCd : requestDTO.getPositions()) {
                bandRecruitmentMapper.insertPosition(bandRcrmtPostNo, positionCd);
            }
        }

        // 5️⃣ 이미지 업로드 및 파일 정보 저장
        if (requestDTO.getImages() != null && !requestDTO.getImages().isEmpty()) {
            List<String> fileIdxList = fileService.saveFiles(
                    requestDTO.getImages(),
                    String.valueOf(bandRcrmtPostNo),
                    "BANDRCRMTBBS",
                    "COMMON"
            );
            log.info("밴드 모집글 이미지 {}개 저장 완료", fileIdxList.size());
        }

        // 6️⃣ 등록된 데이터 조회 및 반환
        return getBandRecruitmentById(bandRcrmtPostNo);
    }

    /**
     * 🎯 밴드 모집글 목록 조회
     */
    @Transactional(readOnly = true)
    public List<BandRecruitmentResponseDTO> getBandRecruitmentList(
            String positionCd, 
            String regionCd, 
            String startAge, 
            String endAge) {
        
        List<BandRecruitment> list = bandRecruitmentMapper.selectBandRecruitmentList(
                positionCd, regionCd, startAge, endAge);

        if (list == null) {
            return new ArrayList<>();
        }

        return list.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * 🎯 밴드 모집글 상세 조회
     */
    @Transactional(readOnly = true)
    public BandRecruitmentResponseDTO getBandRecruitmentById(Long bandRcrmtPostNo) {
        BandRecruitment bandRecruitment = bandRecruitmentMapper.selectBandRecruitmentById(bandRcrmtPostNo);
        
        if (bandRecruitment == null) {
            throw new IllegalArgumentException("존재하지 않는 게시글입니다.");
        }

        return convertToResponseDTO(bandRecruitment);
    }

    /**
     * 🎯 밴드 모집글 수정
     */
    public BandRecruitmentResponseDTO updateBandRecruitment(
            Long bandRcrmtPostNo, 
            BandRecruitmentRequestDTO requestDTO, 
            Long memberId) {
        
        // 1️⃣ 기존 글 존재 여부 확인
        BandRecruitment existing = bandRecruitmentMapper.selectBandRecruitmentById(bandRcrmtPostNo);
        if (existing == null) {
            throw new IllegalArgumentException("존재하지 않는 게시글입니다.");
        }

        // 2️⃣ 권한 체크: 밴드마스터
        boolean isMaster = bandRecruitmentMapper.isBandMaster(memberId, existing.getBandId());
        if (!isMaster) {
            throw new IllegalStateException("수정 권한이 없습니다.");
        }

        // 3️⃣ COMTNBBS 업데이트
        ComtnBbs comtnBbs = ComtnBbs.builder()
                .postNo(existing.getPostNo())
                .postTtl(requestDTO.getTitle())
                .postCn(requestDTO.getContent())
                .build();
        comtnBbsMapper.updateComtnBbs(comtnBbs);

        // 4️⃣ BANDRCRMTBBS 업데이트
        BandRecruitment bandRecruitment = BandRecruitment.builder()
                .bandRcrmtPostNo(bandRcrmtPostNo)
                .prfBgngAgeCd(requestDTO.getStartAge())
                .prfEndAgeCd(requestDTO.getEndAge())
                .areaCd(requestDTO.getRegionCd())
                .build();
        bandRecruitmentMapper.updateBandRecruitment(bandRecruitment);

        // 5️⃣ 포지션 정보 갱신 (기존 삭제 후 재등록)
        bandRecruitmentMapper.deletePositions(bandRcrmtPostNo);
        if (requestDTO.getPositions() != null && !requestDTO.getPositions().isEmpty()) {
            for (String positionCd : requestDTO.getPositions()) {
                bandRecruitmentMapper.insertPosition(bandRcrmtPostNo, positionCd);
            }
        }

        // 6️⃣ 이미지 처리 (기존 삭제 후 새로 업로드)
        if (requestDTO.getImages() != null && !requestDTO.getImages().isEmpty()) {
            try {
                // 기존 이미지 삭제
                fileService.deleteFilesByTarget(
                        String.valueOf(bandRcrmtPostNo),
                        "BANDRCRMTBBS"
                );
                
                // 새 이미지 업로드
                List<String> fileIdxList = fileService.saveFiles(
                        requestDTO.getImages(),
                        String.valueOf(bandRcrmtPostNo),
                        "BANDRCRMTBBS",
                        "COMMON"
                );
                log.info("밴드 모집글 이미지 {}개 저장 완료", fileIdxList.size());
            } catch (Exception e) {
                log.error("이미지 처리 실패: {}", e.getMessage());
            }
        }

        return getBandRecruitmentById(bandRcrmtPostNo);
    }

    /**
     * 🎯 밴드 모집글 삭제
     */
    public void deleteBandRecruitment(Long bandRcrmtPostNo, Long memberId) {
        // 1️⃣ 기존 글 존재 여부 확인
        BandRecruitment existing = bandRecruitmentMapper.selectBandRecruitmentById(bandRcrmtPostNo);
        if (existing == null) {
            throw new IllegalArgumentException("존재하지 않는 게시글입니다.");
        }

        // 2️⃣ 권한 체크
        boolean isMaster = bandRecruitmentMapper.isBandMaster(memberId, existing.getBandId());
        if (!isMaster) {
            throw new IllegalStateException("삭제 권한이 없습니다.");
        }

        // 3️⃣ 포지션 삭제
        bandRecruitmentMapper.deletePositions(bandRcrmtPostNo);

        // 4️⃣ 파일 삭제
        try {
            fileService.deleteFilesByTarget(
                    String.valueOf(bandRcrmtPostNo),
                    "BANDRCRMTBBS"
            );
            log.info("밴드 모집글 {}의 이미지 삭제 완료", bandRcrmtPostNo);
        } catch (Exception e) {
            log.error("밴드 모집글 {}의 이미지 삭제 실패: {}", bandRcrmtPostNo, e.getMessage());
        }

        // 5️⃣ BANDRCRMTBBS 삭제
        bandRecruitmentMapper.deleteBandRecruitment(bandRcrmtPostNo);

        // 6️⃣ COMTNBBS 삭제
        comtnBbsMapper.deleteComtnBbs(existing.getPostNo());
    }

    /**
     * 🔄 Entity → ResponseDTO 변환
     */
    private BandRecruitmentResponseDTO convertToResponseDTO(BandRecruitment bandRecruitment) {
        // 포지션 정보 조회
        List<String> positions = bandRecruitmentMapper.selectPositions(bandRecruitment.getBandRcrmtPostNo());
        if (positions == null) {
            positions = new ArrayList<>();
        }

        // 이미지 정보 조회
        List<String> imageUrls = new ArrayList<>();
        try {
            List<FileResponseDTO> files = fileService.getFilesByTarget(
                    String.valueOf(bandRecruitment.getBandRcrmtPostNo()),
                    "BANDRCRMTBBS"
            );
            
            if (files != null) {
                imageUrls = files.stream()
                        .map(FileResponseDTO::getFileUrl)
                        .collect(Collectors.toList());
            }
        } catch (Exception e) {
            log.error("이미지 조회 실패: {}", e.getMessage());
        }

        return BandRecruitmentResponseDTO.builder()
                .bandRcrmtPostNo(bandRecruitment.getBandRcrmtPostNo())
                .bandId(bandRecruitment.getBandId())
                .bandName(bandRecruitment.getBandName())
                .title(bandRecruitment.getTitle())
                .content(bandRecruitment.getContent())
                .startAge(bandRecruitment.getPrfBgngAgeCd())
                .endAge(bandRecruitment.getPrfEndAgeCd())
                .regionCd(bandRecruitment.getAreaCd())
                .positions(positions)
                .writerMbrId(bandRecruitment.getWriterMbrId())
                .writerName(bandRecruitment.getWriterName())
                .writerProfileImg(bandRecruitment.getWriterProfileImg())
                .regDate(bandRecruitment.getRegDate())
                .images(imageUrls)
                .build();
    }
}