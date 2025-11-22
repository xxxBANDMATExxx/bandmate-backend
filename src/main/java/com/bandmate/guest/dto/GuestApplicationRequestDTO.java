package com.bandmate.guest.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuestApplicationRequestDTO {
    
    private Long guestRecruitmentPostNo;              // 게스트 모집글 번호 (bandPostId)
    private List<String> appliedPositions;      // 신청 포지션 코드 리스트 (다중 선택)
    private String applicationContent;          // 신청 내용 HTML (content)
    private Boolean agreeTerms;                 // 약관 동의
}