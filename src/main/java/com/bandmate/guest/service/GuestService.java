package com.bandmate.guest.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.bandmate.commoncode.mapper.CommonCodeMapper;
import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
import com.bandmate.file.entity.ComtnFile;
import com.bandmate.file.entity.ComtnFileRel;
import com.bandmate.file.mapper.FileMapper;
import com.bandmate.file.service.FileService;
import com.bandmate.file.util.FilesUtils;
import com.bandmate.guest.dto.GuestRequestDTO;
import com.bandmate.guest.dto.GuestResponseDTO;
import com.bandmate.guest.dto.PositionInfoDTO;
import com.bandmate.guest.entity.GuestRcrmtBbs;
import com.bandmate.guest.entity.GuestRcrmtPosition;
import com.bandmate.guest.mapper.GuestMapper;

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
    private final FilesUtils filesUtils;
    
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
        // 1. Entity 조회
        GuestRcrmtBbs guest = guestMapper.getGuestPostById(guestRecruitmentPostNo);
        if (guest == null) throw new CustomException(ErrorCode.NOT_FOUND);

        // 2. DTO 변환 (여기서 postNo가 dto에 쏙 들어감!)
        GuestResponseDTO dto = convertEntityToDto(guest); 
        convertCodesToNames(dto); 

        // 3. 포지션 조회
        List<PositionInfoDTO> positions = guestMapper.getPositionsByGuestPostNo(guestRecruitmentPostNo);
        dto.setPositions(positions);
        
        // 4. 이미지 조회 (⭐ 여기가 핵심!)
        try {
            // [수정 전] guestRecruitmentPostNo로 찾아서 실패했음
            // dto.setImages(fileService.getFilesByTarget(String.valueOf(guestRecruitmentPostNo), "GUESTRCRMTBBS"));
            
            // [수정 후] ✅ 저장할 때 쓴 postNo로 찾으니까 성공함!
            dto.setImages(fileService.getFilesByTarget(
                String.valueOf(dto.getPostNo()), // 👈 dto.getPostNo() 사용
                "GUESTRCRMTBBS"
            ));
        } catch (Exception e) {
            dto.setImages(List.of());
        }

        return dto;
    }

    /**
     * 게스트 모집글 작성
     */
    @Transactional
    public GuestResponseDTO writeGuestPost(GuestRequestDTO dto, Long mbrId, List<MultipartFile> images) {
        
    	
    	dto.setMbrId(mbrId);
    	
    	guestMapper.writeComtnBbs(dto);
    	guestMapper.writeGuestRcrmtBbs(dto);
            	    	
        Long guestPostNo = dto.getGuestRecruitmentPostNo();
        Long postNo = dto.getPostNo();
        
        
        
        savePositions(guestPostNo, dto.getPosition());
        
        if (images != null && !images.isEmpty()) {
            
            List<ComtnFile> uploadFileList = filesUtils.uploadFiles(images);
            log.info("{}<<<< 파일등록ㄷ~~~~~~~~~<",uploadFileList);
            for (ComtnFile file : uploadFileList) { 
                fileMapper.insertFile(file);
                
                ComtnFileRel rel = new ComtnFileRel();
                rel.setFileIdx(file.getfileIdx());
                rel.setTableName("GUESTRCRMTBBS");
                rel.setTargetTypeId(String.valueOf(postNo));
                rel.setTypeCode("COMMON");
                fileMapper.insertFileRelation(rel);
                log.info("{}<<<<<",rel);
            }	
        }
        return getGuestPostDetail(guestPostNo);
    }

    /**
     * 게스트 모집글 수정
     */
    @Transactional
    public GuestResponseDTO editGuestPost(Long guestRecruitmentPostNo, GuestRequestDTO dto, Long mbrId, List<MultipartFile> uploadFileList) {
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
        
        // ⭐ 1. RCRMTPOSITIONGUEST 삭제 (가장 안쪽 자식) ⭐
        // GUESTAPLY를 참조하는 데이터를 먼저 삭제해야 오류가 발생하지 않습니다.
        guestMapper.deleteRcrmtPositionGuestByGuestPostNo(guestRecruitmentPostNo); 
        
        // 2. GUESTAPLY 삭제 (이제 안전하게 삭제 가능)
        guestMapper.deleteGuestAplyByGuestPostNo(guestRecruitmentPostNo);
        
        // 3. GUESTRCRMTPOSITION (모집 포지션) 삭제
        guestMapper.deletePositionsByGuestPostNo(guestRecruitmentPostNo);
        
        // 4. GUESTRCRMTBBS (모집글 부가 정보) 삭제
        guestMapper.deleteGuestRcrmtBbs(guestRecruitmentPostNo);
        
        // 5. COMTNBBS (공통 게시글) 삭제 (가장 마지막 부모)
        guestMapper.deleteComtnBbs(guest.getPostNo());
        
        // log.info("게스트 모집글 {} 삭제 완료", guestRecruitmentPostNo);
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
        dto.setPostNo(entity.getPostNo());
        dto.setPostTitle(entity.getPostTitle());
        dto.setPostContent(entity.getPostContent());
        dto.setRcrmtCmplYn(entity.getRcrmtCmplYn() == null ? "N" : entity.getRcrmtCmplYn());
        dto.setMbrId(entity.getMbrId());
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
        dto.setAreaCd(entity.getAreaCd());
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
    
    @Transactional
    public void completeRecruitment(Long guestRecruitmentPostNo) {
        // 1. 게시글 존재 확인
        GuestRcrmtBbs guest = guestMapper.getGuestPostById(guestRecruitmentPostNo);
        if (guest == null) throw new CustomException(ErrorCode.NOT_FOUND);

        // 2. 모집 완료 상태로 업데이트 (Mapper 호출)
        guestMapper.completeGuestRecruitment(guestRecruitmentPostNo);
    }
    
    
}