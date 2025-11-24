package com.bandmate.band.entity;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 밴드 일정 엔티티
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BandSchedule {
    
    private Long bandSchdlId;       // 밴드일정 ID (PK)
    private Long bandId;            // 밴드 ID (FK)
    private LocalDateTime bgngDt;   // 시작일 (datetime)
    private LocalDateTime endDt;    // 종료일 (datetime)
    private String bandSchdlTtl;    // 밴드일정제목
    private String bandSchdlCn;     // 밴드일정내용
    private String colorCd;         // 색상 RGB코드
    private Long wrtrMbrId;         // 작성자 회원 ID
    
    // JOIN 결과
    private String writerNickname;      // 작성자 닉네임
    private String writerProfileImage;  // 작성자 프로필 이미지
    private Boolean isWriterMaster;     // 작성자가 마스터인지 여부
}