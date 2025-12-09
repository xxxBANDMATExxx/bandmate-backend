package com.bandmate.guest.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PositionInfoDTO {
    
    private String positionCd;          // 포지션 코드
    private String positionName;        // 포지션 이름 (드럼, 베이스 등)
    private Integer recruitmentNope;          // 모집 인원수
    private Integer confirmedCount;     // 확정된 인원수
    
    /**
     * 남은 인원수 계산
     */
    public Integer getRemainingCount() {
        if (recruitmentNope == null || confirmedCount == null) {
            return recruitmentNope;
        }
        return recruitmentNope - confirmedCount;
    }
    
    /**
     * 모집 완료 여부
     */
    public Boolean isCompleted() {
        Integer remaining = getRemainingCount();
        return remaining != null && remaining <= 0;
    }
}