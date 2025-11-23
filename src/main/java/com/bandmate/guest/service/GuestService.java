package com.bandmate.guest.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
import com.bandmate.file.service.FileService;
import com.bandmate.guest.dto.GuestRequestDTO;
import com.bandmate.guest.dto.GuestResponseDTO;
import com.bandmate.guest.entity.GuestRcrmtBbs;
import com.bandmate.guest.entity.GuestRcrmtPosition;
import com.bandmate.guest.mapper.GuestMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Transactional
@Slf4j
@RequiredArgsConstructor
@Service("guestService") 
public class GuestService { 

    private final GuestMapper guestMapper;
    private final FileService fileService;

    private static final String GUEST_BBS_SE_CD = "bbs_se_cd_11";
    /**
     * @write 게스트 모집글 등록
     */
    public GuestResponseDTO writeGuestPost(GuestRequestDTO requestDTO, Long memberId) {
        
        // 1. COMTNBBS 저장
        GuestRcrmtBbs guest = new GuestRcrmtBbs();
        guest.setMbrId(memberId);
        guest.setBbsSeCd(GUEST_BBS_SE_CD);
        guest.setPostTitle(requestDTO.getPostTitle()); 
        guest.setPostContent(requestDTO.getPostContent()); 
        
        guestMapper.writeComtnBbs(guest);
        
        if (guest.getPostNo() == null) {
            throw new CustomException(ErrorCode.DATABASE_ERROR);
        }
        
        // 2. GUESTRCRMTBBS 저장
        guest.setPreferBeginAgeCd(requestDTO.getPreferBeginAgeCd()); 
        guest.setPreferEndAgeCd(requestDTO.getPreferEndAgeCd()); 
        guest.setAreaCd(requestDTO.getAreaCd()); 
        guest.setActYmd(requestDTO.getScheduledDate());
        guest.setPrfSexdstnCd(requestDTO.getGender());
        
        guestMapper.writeGuestRcrmtBbs(guest);
        
        Long guestRecruitmentPostNo = guest.getGuestRecruitmentPostNo();
        if (guestRecruitmentPostNo == null) {
            throw new CustomException(ErrorCode.DATABASE_ERROR);
        }
        
        // 3. 포지션 저장
        writeRecruitmentPositions(guestRecruitmentPostNo, requestDTO.getPosition());
        
        // 4. 이미지 저장
        saveImages(guestRecruitmentPostNo, requestDTO.getImages());
        
        return getGuestPostDetail(guestRecruitmentPostNo);
    }

    /**
     * @get 게스트 모집글 목록 조회
     */
    public List<GuestResponseDTO> getGuestPostList(
             String region, String startAge, String endAge, 
             String gender, String position) {
        
        List<GuestResponseDTO> guests = guestMapper.getGuestPostList(
             region, startAge, endAge, gender, position);
        
        return guests != null ? guests : new ArrayList<>();
    }

    /**
     * @get 게스트 모집글 상세 조회
     */
    public GuestResponseDTO getGuestPostDetail(Long guestRecruitmentPostNo) {
        
        GuestRcrmtBbs guest = guestMapper.getGuestPostById(guestRecruitmentPostNo);
        
        if (guest == null) {
            throw new CustomException(ErrorCode.NOT_FOUND); 
        }
        
        // DTO 매핑 로직 (생략) - 실제 구현 시 Entity 필드를 DTO 필드에 매핑해야 합니다.
        GuestResponseDTO dto = new GuestResponseDTO();
        // ...
        
        // 포지션 조회
        dto.setPositions(guestMapper.getPositionsByGuestPostNo(guestRecruitmentPostNo));
        
        // 이미지 조회
        dto.setImages(fileService.getFilesByTarget(
             String.valueOf(guestRecruitmentPostNo), "GUESTRCRMTBBS"));
        
        // 상태 계산 (calcRemainingCount 사용)
        boolean isCompleted = dto.getPositions().stream()
             .allMatch(p -> p.getRemainingCount() != null && p.getRemainingCount() <= 0);
        dto.setStatus(isCompleted ? "마감" : "모집중");
        
        return dto;
    }

    /**
     * @edit 게스트 모집글 수정
     */
    public GuestResponseDTO editGuestPost( 
             Long guestRecruitmentPostNo, GuestRequestDTO requestDTO, Long memberId) {
        
        GuestRcrmtBbs guest = guestMapper.getGuestPostById(guestRecruitmentPostNo);
        if (guest == null || !guest.getMbrId().equals(memberId)) { 
            throw new CustomException(ErrorCode.FORBIDDEN);
        }
      
        // 수정
        guest.setPostTitle(requestDTO.getPostTitle());
        guest.setPostContent(requestDTO.getPostContent());
        guest.setPreferBeginAgeCd(requestDTO.getPreferBeginAgeCd());
        guest.setPreferEndAgeCd(requestDTO.getPreferEndAgeCd());
        guest.setAreaCd(requestDTO.getAreaCd());
        guest.setActYmd(requestDTO.getScheduledDate());
        guest.setPrfSexdstnCd(requestDTO.getGender());
        
        guestMapper.editComtnBbs(guest);
        guestMapper.editGuestRcrmtBbs(guest);
        
        // 포지션 재등록 
        guestMapper.deletePositionsByGuestPostNo(guestRecruitmentPostNo); 
        writeRecruitmentPositions(guestRecruitmentPostNo, requestDTO.getPosition());
        
        // 이미지 재등록
        fileService.deleteFilesByTarget(String.valueOf(guestRecruitmentPostNo), "GUESTRCRMTBBS");
        saveImages(guestRecruitmentPostNo, requestDTO.getImages());
        
        return getGuestPostDetail(guestRecruitmentPostNo); 
    }

    /**
     * @delete 게스트 모집글 삭제
     */
    public void deleteGuestPost(Long guestRecruitmentPostNo, Long memberId) { 
        
        GuestRcrmtBbs guest = guestMapper.getGuestPostById(guestRecruitmentPostNo);
        if (guest == null || !guest.getMbrId().equals(memberId)) { 
            throw new CustomException(ErrorCode.FORBIDDEN);
        }
        
        fileService.deleteFilesByTarget(String.valueOf(guestRecruitmentPostNo), "GUESTRCRMTBBS");
        guestMapper.deletePositionsByGuestPostNo(guestRecruitmentPostNo); 
        guestMapper.deleteGuestRcrmtBbs(guestRecruitmentPostNo);
        guestMapper.deleteComtnBbs(guest.getPostNo());
    }

    // Private 메서드
    private void writeRecruitmentPositions(Long guestRecruitmentPostNo, Map<String, Integer> positions) {
        if (positions != null && !positions.isEmpty()) {
            positions.forEach((positionCd, count) -> {
                GuestRcrmtPosition position = new GuestRcrmtPosition();
                position.setPositionCd(positionCd);
                position.setGuestRecruitmentPostNo(guestRecruitmentPostNo); 
                position.setRcrmtNope(count);
                
                guestMapper.writeRcrmtPosition(position); 
            });
        }
    }

    private void saveImages(Long guestRcrmtPostNo, List<org.springframework.web.multipart.MultipartFile> images) {
        if (images != null && !images.isEmpty()) {
            log.info("Saving {} images for post {}", images.size(), guestRcrmtPostNo);
        }
    }
}