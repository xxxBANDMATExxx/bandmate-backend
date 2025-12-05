package com.bandmate.performance.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
import com.bandmate.file.dto.FileResponseDTO;
import com.bandmate.file.service.FileService;
import com.bandmate.performance.dto.PerformanceRequestDTO;
import com.bandmate.performance.dto.PerformanceResponseDTO;
import com.bandmate.performance.entity.EventBbs;
import com.bandmate.performance.entity.EventGenre;
import com.bandmate.performance.mapper.PerformanceMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Transactional
@Slf4j
@RequiredArgsConstructor
@Service
public class PerformanceService {

    private final PerformanceMapper performanceMapper;
    private final FileService fileService;

    // ============================================
    // 📌 Public API 메서드들
    // ============================================

    /**
     * 공연 안내 글 생성
     */
    public PerformanceResponseDTO createPerformance(PerformanceRequestDTO requestDTO, Long memberId) {
        
        // 1. COMTNBBS 저장
        EventBbs eventBbs = new EventBbs();
        eventBbs.setPostTtl(requestDTO.getPostTtl());
        eventBbs.setPostCn(requestDTO.getPostCn());
        eventBbs.setWrtrMbrId(memberId);
        eventBbs.setBbsSeCd("bbs_se_cd_04");
        
        int count = performanceMapper.insertComtnBbs(eventBbs);
        if (count > 0) log.info("게시글 등록 수: {}", count);
        
        Long postNo = eventBbs.getPostNo();
        if (postNo == null) throw new CustomException(ErrorCode.DATABASE_ERROR);
        
        // 2. EVENTBBS 저장
        eventBbs.setEventPlcAddr(requestDTO.getEventPlcAddr());
        eventBbs.setEventPlcDtlAddr(requestDTO.getEventPlcDtlAddr());
        eventBbs.setEventBgngDt(requestDTO.getEventBgngDt());
        eventBbs.setEventEndDt(requestDTO.getEventEndDt());
        eventBbs.setEventFeeAmt(requestDTO.getEventFeeAmt());
        
        count = performanceMapper.insertEventBbs(eventBbs);
        if (count > 0) log.info("공연 정보 등록 수: {}", count);
        
        Long eventPostNo = eventBbs.getEventPostNo();
        if (eventPostNo == null) throw new CustomException(ErrorCode.DATABASE_ERROR);
        
        // 3. EVENTGENRE 저장
        EventGenre eventGenre = new EventGenre();
        eventGenre.setEventPostNo(eventPostNo);
        eventGenre.setGenreCd(requestDTO.getGenreCd());
        
        count = performanceMapper.insertEventGenre(eventGenre);
        if (count > 0) log.info("장르 등록 수: {}", count);
        
        // 4. 이미지 저장
        if (requestDTO.getImages() != null && !requestDTO.getImages().isEmpty()) {
            List<String> fileNos = fileService.saveFiles(
                requestDTO.getImages(),
                String.valueOf(eventPostNo),
                "EVENTBBS",
                "COMMON"
            );
            log.info("공연 이미지 {}개 저장 완료", fileNos.size());
        }
        
        return convertToResponseDTOForDetail(eventPostNo);
    }

    /**
     * 공연 안내 글 목록 조회
     */
    public List<PerformanceResponseDTO> getPerformanceList(String genreCd, String startDate, String endDate, String status, String region) {
        
        log.info("=== 공연 목록 조회 시작 ===");
        log.info("파라미터 - genreCd: {}, startDate: {}, endDate: {}, status: {}, region: {}", 
            genreCd, startDate, endDate, status, region);
        
        List<EventBbs> performances = performanceMapper.getEventBbsList(genreCd, startDate, endDate, status, region);
        log.info("✅ 조회된 목록 개수: {}", performances.size());
        
        if (performances == null || performances.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 🔥 변경: 이미 조회된 데이터로 바로 DTO 변환 (추가 쿼리 없음)
        List<PerformanceResponseDTO> result = performances.stream()
                .map(this::convertToResponseDTOForList)
                .collect(Collectors.toList());
        
        return result;
    }

    /**
     * 공연 안내 글 상세 조회
     */
    public PerformanceResponseDTO getPerformanceById(Long eventPostNo) {
        EventBbs eventBbs = performanceMapper.getEventBbsById(eventPostNo);
        
        if (eventBbs == null) {
            throw new IllegalArgumentException("존재하지 않는 공연 안내 글입니다.");
        }
        
        return convertToResponseDTOForDetail(eventPostNo);
    }

    /**
     * 공연 안내 글 수정
     */
    public PerformanceResponseDTO updatePerformance(
            Long eventPostNo, 
            PerformanceRequestDTO requestDTO, 
            Long memberId) {
        
        // 1. 검증
        EventBbs eventBbs = validateAndGetPerformance(eventPostNo, memberId);
        
        // 2. 기존 이미지 삭제
        deleteExistingImages(eventPostNo);
        
        // 3. 게시글 기본 정보 업데이트
        updatePerformanceBasicInfo(eventBbs, requestDTO);
        performanceMapper.updateComtnBbs(eventBbs);
        performanceMapper.updateEventBbs(eventBbs);
        
        // 4. 장르 업데이트
        EventGenre eventGenre = new EventGenre();
        eventGenre.setEventPostNo(eventPostNo);
        eventGenre.setGenreCd(requestDTO.getGenreCd());
        performanceMapper.updateEventGenre(eventGenre);
        
        // 5. 새 이미지 저장
        if (requestDTO.getImages() != null && !requestDTO.getImages().isEmpty()) {
            List<String> fileNos = fileService.saveFiles(
                requestDTO.getImages(),
                String.valueOf(eventPostNo),
                "EVENTBBS",
                "COMMON"
            );
            log.info("공연 이미지 {}개 저장 완료", fileNos.size());
        }
        
        return convertToResponseDTOForDetail(eventPostNo);
    }

    /**
     * 공연 안내 글 삭제
     */
    public void deletePerformance(Long eventPostNo, Long memberId) {
        // 1. 검증
        EventBbs eventBbs = validateAndGetPerformance(eventPostNo, memberId);
        
        // 2. 이미지 삭제
        deleteExistingImages(eventPostNo);
        
        // 3. DB 삭제
        performanceMapper.deleteEventGenre(eventPostNo);
        performanceMapper.deleteEventBbs(eventPostNo);
        performanceMapper.deleteComtnBbs(eventBbs.getPostNo());
        
        log.info("공연 안내 글 {} 삭제 완료", eventPostNo);
    }

    // ============================================
    // 🔧 Private 공통 메서드들
    // ============================================

    /**
     * 공연 안내 글 검증
     */
    private EventBbs validateAndGetPerformance(Long eventPostNo, Long memberId) {
        EventBbs eventBbs = performanceMapper.getEventBbsById(eventPostNo);
        
        if (eventBbs == null) {
            throw new IllegalArgumentException("존재하지 않는 공연 안내 글입니다.");
        }
        
        // 본인 확인
        if (!eventBbs.getWrtrMbrId().equals(memberId)) {
            throw new IllegalArgumentException("본인의 게시글만 수정/삭제할 수 있습니다.");
        }
        
        return eventBbs;
    }

    /**
     * 기존 이미지 삭제
     */
    private void deleteExistingImages(Long eventPostNo) {
        try {
            fileService.deleteFilesByTarget(
                String.valueOf(eventPostNo),
                "EVENTBBS"
            );
            log.info("공연 {}의 이미지 삭제 완료", eventPostNo);
        } catch (Exception e) {
            log.error("공연 {}의 이미지 삭제 실패: {}", eventPostNo, e.getMessage());
        }
    }

    /**
     * 게시글 기본 정보 업데이트
     */
    private void updatePerformanceBasicInfo(EventBbs eventBbs, PerformanceRequestDTO dto) {
        eventBbs.setPostTtl(dto.getPostTtl());
        eventBbs.setPostCn(dto.getPostCn());
        eventBbs.setEventPlcAddr(dto.getEventPlcAddr());
        eventBbs.setEventPlcDtlAddr(dto.getEventPlcDtlAddr());
        eventBbs.setEventBgngDt(dto.getEventBgngDt());
        eventBbs.setEventEndDt(dto.getEventEndDt());
        eventBbs.setEventFeeAmt(dto.getEventFeeAmt());
    }

    /**
     * 목록 조회용 Entity → Response DTO 변환 (추가 쿼리 없음)
     */
    private PerformanceResponseDTO convertToResponseDTOForList(EventBbs eventBbs) {
        String status = "공연중";
        if (eventBbs.getEventEndDt() != null && 
            eventBbs.getEventEndDt().isBefore(LocalDateTime.now())) {
            status = "공연종료";
        }
        
        // 🎯 목록에서는 이미지 없이 반환 (이미 조회된 데이터만 사용)
        return new PerformanceResponseDTO(
        		eventBbs.getEventPostNo(),      
                eventBbs.getPostNo(),           
                eventBbs.getPostTtl(),          
                eventBbs.getPostCn(),           
                eventBbs.getEventPlcAddr(),     
                eventBbs.getEventPlcDtlAddr(),  
                eventBbs.getEventBgngDt(),      
                eventBbs.getEventEndDt(),       
                eventBbs.getEventFeeAmt(),      
                eventBbs.getGenreCd(),          
                eventBbs.getGenreName(),        
                status,                         
                new ArrayList<>(),              
                eventBbs.getWrtrMbrId(),        
                eventBbs.getWrtrMbrNickname(),
                eventBbs.getWrtrMbrRegion()
        );
    }

    /**
     * 상세 조회용 Entity → Response DTO 변환 (추가 쿼리 실행)
     */
    private PerformanceResponseDTO convertToResponseDTOForDetail(Long eventPostNo) {
        // 1. EventBbs 조회
        EventBbs eventBbs = performanceMapper.getEventBbsById(eventPostNo);
        
        // 2. EventGenre 조회
        EventGenre eventGenre = performanceMapper.getEventGenreById(eventPostNo);
        
        // 3. 이미지 조회
        List<FileResponseDTO> images = fileService.getFilesByTarget(
            String.valueOf(eventPostNo),
            "EVENTBBS"
        );
        
        String status = "공연중";
        if (eventBbs.getEventEndDt() != null && 
            eventBbs.getEventEndDt().isBefore(LocalDateTime.now())) {
            status = "공연종료";
        }
        
        return new PerformanceResponseDTO(
                eventBbs.getEventPostNo(),                              
                eventBbs.getPostNo(),                                   
                eventBbs.getPostTtl(),                                  
                eventBbs.getPostCn(),                                   
                eventBbs.getEventPlcAddr(),                             
                eventBbs.getEventPlcDtlAddr(),                          
                eventBbs.getEventBgngDt(),                              
                eventBbs.getEventEndDt(),                               
                eventBbs.getEventFeeAmt(),                              
                eventGenre != null ? eventGenre.getGenreCd() : null,    
                eventBbs.getGenreName(),                                
                status,                                                 
                images,                                                 
                eventBbs.getWrtrMbrId(),
                eventBbs.getWrtrMbrNickname(),
                eventBbs.getWrtrMbrRegion()
            );
    }
}