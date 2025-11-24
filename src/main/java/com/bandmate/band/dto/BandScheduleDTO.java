package com.bandmate.band.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 밴드 일정 응답 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BandScheduleDTO {
    
    private Long bandSchdlId;           // 일정 ID
    private Long bandId;                // 밴드 ID
    private LocalDateTime bgngDt;       // 시작일시
    private LocalDateTime endDt;        // 종료일시
    private String bandSchdlTtl;        // 일정 제목
    private String bandSchdlCn;         // 일정 내용
    private String colorCd;             // 색상 코드 (RGB)
    
    // 작성자 정보
    private Long wrtrMbrId;             // 작성자 회원 ID
    private String writerNickname;      // 작성자 닉네임
    private String writerProfileImage;  // 작성자 프로필 이미지
    private Boolean isWriterMaster;     // 작성자가 마스터인지 여부
}