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
        List<GuestResponseDTO> posts = guestMapper.getGuestPostList(region, startAge, endAge, gender, position);
        
        if (posts != null) {
            for (GuestResponseDTO post : posts) {
                convertCodesToNames(post);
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
        // 1. Entity 조회 (XML에서 postNo 매핑이 잘 되어야 함)
        GuestRcrmtBbs guest = guestMapper.getGuestPostById(guestRecruitmentPostNo);
        if (guest == null) throw new CustomException(ErrorCode.NOT_FOUND);

        // 2. DTO 변환
        GuestResponseDTO dto = convertEntityToDto(guest); 
        convertCodesToNames(dto); 

        // 3. 포지션 & 이미지 조회
        List<PositionInfoDTO> positions = guestMapper.getPositionsByGuestPostNo(guestRecruitmentPostNo);
        dto.setPositions(positions);
        
        try {
            dto.setImages(fileService.getFilesByTarget(String.valueOf(guestRecruitmentPostNo), "GUESTRCRMTBBS"));
        } catch (Exception e) {
            dto.setImages(List.of());
        }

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
        GuestRcrmtBbs guest = new GuestRcrmtBbs();
        guest.setMbrId(mbrId);
        guest.setPostTitle(dto.getPostTitle());
        guest.setPostContent(dto.getPostContent());
        guestMapper.writeComtnBbs(guest);
        
        guest.setPostNo(guest.getPostNo());
        mapDtoToEntity(dto, guest);
        guestMapper.writeGuestRcrmtBbs(guest);
        
        Long guestPostNO = guest.getGuestRecruitmentPostNo();
        
        savePositions(guestPostNO, dto.getPosition());
        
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

        guest.setPostTitle(dto.getPostTitle());
        guest.setPostContent(dto.getPostContent());
        guestMapper.editComtnBbs(guest);
        
        mapDtoToEntity(dto, guest);
        guestMapper.editGuestRcrmtBbs(guest);
        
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
        dto.setWriterEmail(entity.getWriterEmail());        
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
        if (dto.getAreaCd() != null) {
            dto.setProvinceName(getCodeName(dto.getAreaCd()));
        }
        String genderName = getCodeName(dto.getGender());
        dto.setGender(genderName != null ? genderName : "성별무관");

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
    
    public List<GuestResponseDTO> getMyGuestPosts(Long memberId) {
        return guestMapper.selectMyGuestPosts(memberId);
    }
}