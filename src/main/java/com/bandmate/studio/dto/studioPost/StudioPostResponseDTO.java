package com.bandmate.studio.dto.studioPost;

import java.time.LocalDateTime;
import java.util.List;

import com.bandmate.studio.dto.studio.RoomResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
public class StudioPostResponseDTO {
	
    // === 게시글 정보 ===
    private Long postNo;                          // POST_NO (PK)
    private String postTitle;                     // POST_TTL
    private String postContent;                   // POST_CN
    private LocalDateTime firstRegistrationDate;  // FRST_REG_DT
    private Integer inquiryCount;                 // INQ_CNT
    
    // === 작성자 정보 ===
    private Long writerMemberId;                  // WRTR_MBR_ID
    private String writerMemberNickname;          // MBR.NKNM (JOIN)
    private String writerProfileImageUrl;         // 프로필 이미지 URL (FILE 테이블 JOIN)
    
    // === 스튜디오 기본 정보 ===
    private Long studioSn;                        // STUDIO_SN
    private String studioName;                    // STUDIO_NM
    private String studioTelephoneNumber;         // STUDIO_TELNO
    private String studioAddress;                 // STUDIO_ADDR
    private String studioDetailAddress;           // STUDIO_DTL_ADDR
    private String studioBeginningTime;           // STUDIO_BGNG_TM (Time → String)
    private String studioEndTime;                 // STUDIO_END_TM (Time → String)
    private String regionName;                    // 지역명 (공통코드 조인)
    
    // === 방 목록 ===
    private List<RoomResponseDTO> rooms;          // 기존 DTO 재사용
    
    // === 시설 정보 ===
    private List<FacilityInfo> facilities;        // 시설 리스트
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FacilityInfo {
        private String code; // 시설 코드 (STUDIO_FCLT_CD)
        private String name; // 시설명 (COMTN_CD_NM)
    }
	
}