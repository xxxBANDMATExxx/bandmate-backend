package com.bandmate.band.dto;

import lombok.Data;

/**
 * 밴드 가입 신청/수정 요청 DTO
 */
@Data
public class BandJoinApplyRequestDTO {
    
    private Long bandRcrmtPostNo;        // 모집글 번호
    private String appliedPositionCd;    // 신청 포지션 코드 (예: position_04)
    private String message;              // 신청 내용
}