package com.bandmate.guest.service;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bandmate.common.response.ApiResponse;
import com.bandmate.commoncode.mapper.CommonCodeMapper;
import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
import com.bandmate.file.entity.ComtnFile;
import com.bandmate.file.entity.ComtnFileRel;
import com.bandmate.file.mapper.FileMapper;
import com.bandmate.file.service.FileService;
import com.bandmate.guest.dto.GuestApplicationResponseDTO;
import com.bandmate.guest.dto.GuestRequestDTO;
import com.bandmate.guest.dto.GuestResponseDTO;
import com.bandmate.guest.dto.PositionInfoDTO;
import com.bandmate.guest.entity.GuestRcrmtBbs;
import com.bandmate.guest.entity.GuestRcrmtPosition;
import com.bandmate.guest.mapper.GuestMapper;
import com.bandmate.security.model.CustomUserDetails;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class GuestService {
    
    private final GuestMapper guestMapper;
    private final FileService fileService;
    private final CommonCodeMapper commonCodeMapper;
    private final FileMapper fileMapper;
    
    /**
     * 게스트 모집글 목록 조회
     */
    @Transactional(readOnly = true)
    public List<GuestResponseDTO> getGuestPostList(String region, String startAge, String endAge, String gender, String position) {
        // 1. 게시글 기본 정보 조회
        List<GuestResponseDTO> posts = guestMapper.getGuestPostList(region, startAge, endAge, gender, position);
        
        if (posts != null) {
            for (GuestResponseDTO post : posts) {
                // 2. 공통코드 이름 변환 (기존 로직)
                convertCodesToNames(post);
                
                // ✅ [추가] 3. 각 게시글에 해당하는 포지션 목록 조회하여 세팅
                try {
                    List<PositionInfoDTO> positions = guestMapper.getPositionsByGuestPostNo(post.getGuestRecruitmentPostNo());
                    post.setPositions(positions);
                } catch (Exception e) {
                    log.warn("포지션 조회 실패 (postNO: {}): {}", post.getGuestRecruitmentPostNo(), e.getMessage());
                }
            }
        }
        return posts;
    }
    
    /**
     * 게스트 모집글 상세 조회
     */
    @Transactional(readOnly = true)
    public GuestResponseDTO getGuestPostDetail(Long guestRecruitmentPostNo) {
        GuestRcrmtBbs guest = guestMapper.getGuestPostById(guestRecruitmentPostNo);
        if (guest == null) throw new CustomException(ErrorCode.NOT_FOUND);

        GuestResponseDTO dto = convertEntityToDto(guest); 
        convertCodesToNames(dto); 

        // 포지션 & 이미지 조회
        List<PositionInfoDTO> positions = guestMapper.getPositionsByGuestPostNo(guestRecruitmentPostNo);
        dto.setPositions(positions);
        
        try {
            dto.setImages(fileService.getFilesByTarget(String.valueOf(guestRecruitmentPostNo), "GUESTRCRMTBBS"));
        } catch (Exception e) {
            dto.setImages(List.of());
        }

        // 상태 계산 (마감 여부)
        boolean isCompleted = positions != null && !positions.isEmpty() && 
                              positions.stream().allMatch(PositionInfoDTO::isCompleted);
        dto.setStatus(isCompleted ? "마감" : "모집중");

        return dto;
    }

    /**
     * 게스트 모집글 작성
     */
    @Transactional
    public GuestResponseDTO writeGuestPost(GuestRequestDTO dto, Long mbrId, List<ComtnFile> uploadFileList) {
        // 1. COMTNBBS (공통 게시판)
        GuestRcrmtBbs guest = new GuestRcrmtBbs();
        guest.setMbrId(mbrId);
        guest.setPostTitle(dto.getPostTitle());
        guest.setPostContent(dto.getPostContent());
        guestMapper.writeComtnBbs(guest);
        
        // 2. GUESTRCRMTBBS (게스트 상세)
        guest.setPostNo(guest.getPostNo());
        mapDtoToEntity(dto, guest); // DTO -> Entity 매핑
        guestMapper.writeGuestRcrmtBbs(guest);
        
        Long guestPostNO = guest.getGuestRecruitmentPostNo();
        
        // 3. 포지션 저장
        savePositions(guestPostNO, dto.getPosition());
        
        // 4. 이미지 매핑 저장
        if(uploadFileList != null) {
            registerPostImages(guest.getPostNo(), uploadFileList);
        }
        
        return getGuestPostDetail(guestPostNO);
    }

    /**
     * 게스트 모집글 수정
     */
    @Transactional
    public GuestResponseDTO editGuestPost(Long guestRecruitmentPostNo, GuestRequestDTO dto, Long mbrId) {
        GuestRcrmtBbs guest = guestMapper.getGuestPostById(guestRecruitmentPostNo);
        validateOwner(guest, mbrId);

        // 업데이트
        guest.setPostTitle(dto.getPostTitle());
        guest.setPostContent(dto.getPostContent());
        guestMapper.editComtnBbs(guest);
        
        mapDtoToEntity(dto, guest);
        guestMapper.editGuestRcrmtBbs(guest);
        
        // 포지션 재설정
        guestMapper.deletePositionsByGuestPostNo(guestRecruitmentPostNo);
        savePositions(guestRecruitmentPostNo, dto.getPosition());
        
        return getGuestPostDetail(guestRecruitmentPostNo);
    }

    /**
     * 게스트 모집글 삭제
     */
    @Transactional
    public void deleteGuestPost(Long guestRecruitmentPostNo, Long mbrId) {
        GuestRcrmtBbs guest = guestMapper.getGuestPostById(guestRecruitmentPostNo);
        validateOwner(guest, mbrId);
        
        guestMapper.deletePositionsByGuestPostNo(guestRecruitmentPostNo);
        guestMapper.deleteGuestRcrmtBbs(guestRecruitmentPostNo);
        guestMapper.deleteComtnBbs(guest.getPostNo());
    }

    // ================= Private Helper Methods =================

    private void validateOwner(GuestRcrmtBbs guest, Long mbrId) {
        if (guest == null) throw new IllegalArgumentException("게시글을 찾을 수 없습니다.");
        if (!guest.getMbrId().equals(mbrId)) throw new IllegalArgumentException("권한이 없습니다.");
    }

    private void savePositions(Long guestPostNO, Map<String, Integer> positions) {
        if (positions != null) {
            positions.forEach((code, count) -> {
                GuestRcrmtPosition pos = new GuestRcrmtPosition();
                pos.setGuestRecruitmentPostNo(guestPostNO);
                pos.setPositionCd(code);
                pos.setRcrmtNope(count);
                guestMapper.writeRcrmtPosition(pos);
            });
        }
    }

    private void registerPostImages(Long targetId, List<ComtnFile> files) {
        for (ComtnFile file : files) {
            fileMapper.insertFile(file);
            ComtnFileRel rel = new ComtnFileRel();
            rel.setFileIdx(file.getfileIdx());
            rel.setTableName("GUESTRCRMBBS");
            rel.setTargetTypeId(String.valueOf(targetId));
            rel.setTypeCode("COMMON");
            fileMapper.insertFileRelation(rel);
        }
    }

    private void mapDtoToEntity(GuestRequestDTO dto, GuestRcrmtBbs entity) {
        entity.setPreferBeginAgeCd(dto.getPreferBeginAgeCd());
        entity.setPreferEndAgeCd(dto.getPreferEndAgeCd());
        entity.setAreaCd(dto.getAreaCd());
        entity.setActYmd(dto.getScheduledDate());
        entity.setPrfSexdstnCd(dto.getGender());
    }

    private GuestResponseDTO convertEntityToDto(GuestRcrmtBbs entity) {
        GuestResponseDTO dto = new GuestResponseDTO();
        dto.setGuestRecruitmentPostNo(entity.getGuestRecruitmentPostNo());
        dto.setPostNO(entity.getPostNo());
        dto.setPostTitle(entity.getPostTitle());
        dto.setPostContent(entity.getPostContent());
        dto.setWriterMbrId(entity.getMbrId());
        dto.setWriterNickname(entity.getWriterNickname());
        dto.setWriterProfileImg(entity.getWriterProfileImg());
        dto.setActYmd(entity.getActYmd());
        dto.setFirstRegDate(entity.getFirstRegDate());
        dto.setLastModifyDate(entity.getLastModifyDate());
        dto.setViewCount(entity.getInquiryCount());
        dto.setAreaCd(entity.getAreaCd());
        dto.setPreferBeginAgeCd(entity.getPreferBeginAgeCd());
        dto.setPreferEndAgeCd(entity.getPreferEndAgeCd());
        dto.setGender(entity.getPrfSexdstnCd());
        return dto;
    }

    private void convertCodesToNames(GuestResponseDTO dto) {
        // 지역 이름
        if (dto.getAreaCd() != null) {
            dto.setProvinceName(getCodeName(dto.getAreaCd()));
        }
        // 성별
        String genderName = getCodeName(dto.getGender());
        dto.setGender(genderName != null ? genderName : "성별무관");

        // 연령대
        String start = getCodeName(dto.getPreferBeginAgeCd());
        String end = getCodeName(dto.getPreferEndAgeCd());
        dto.setAgeRange((start != null && end != null) ? start + " ~ " + end : "연령무관");
    }

    private String getCodeName(String code) {
        if (code == null || code.isEmpty()) return null;
        try {
            return commonCodeMapper.getCodeName(code);
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 내가 작성한 게스트 모집글 목록 조회
     * @param memberId 회원 ID
     * @return 내가 작성한 게스트 모집글 리스트
     */
    public List<GuestResponseDTO> getMyGuestPosts(Long memberId) {
        // memberId로 작성한 게스트 모집글 조회
        return guestMapper.selectMyGuestPosts(memberId);
    }
}