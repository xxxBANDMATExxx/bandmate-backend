package com.bandmate.guest.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuestRcrmtBbs {
    
    // ======================================
    // 1. GUESTRCRMTBBS (게스트 모집글)
    // ======================================
    private Long guestRecruitmentPostNo;   // GUEST_RCRMT_POST_NO (PK)
    private Long postNo;                   // POST_NO (FK)
    
    private String preferBeginAgeCd;       // PRF_BGNG_AGE_CD
    private String preferEndAgeCd;         // PRF_END_AGE_CD
    private String areaCd;                 // AREA_CD
    private LocalDate actYmd;              // ACT_YMD
    private String prfSexdstnCd;           // PRF_SEXDSTN_CD
    private String rcrmtCmplYn;
    
    // ======================================
    // 2. COMTNBBS (공통 게시판 - JOIN용)
    // ======================================
    private String postTitle;              // 게시글 제목 (COMTNBBS)
    private String postContent;               // 게시글 내용 (COMTNBBS)
    private Long mbrId;                    // WRTR_MBR_ID
    private String bbsSeCd;                // BBS_SE_CD
    private Integer inquiryCount;          // INQ_CNT
    
    private LocalDateTime firstRegDate;    // FRST_REG_DT
    private LocalDateTime lastModifyDate;  // LAST_MDFCN_DT
    
    // ======================================
    // 3. MBR (회원 - JOIN용)
    // ======================================
    private String writerNickname;         // NKNM
    private String writerEmail;         	// MBR_EML
    private String writerProfileImg;       // PROFILE_FILE_IDX
}