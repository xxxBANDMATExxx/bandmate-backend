package com.bandmate.band.dto;

import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

// 서버가 클라이언트에게 밴드 멤버 정보를 응답으로 보낼 때 사용하는 데이터
@Getter
@Setter
public class BandMemberResponseDTO {
    
    // DB의 모든 주요 컬럼을 포함
    private Long bandMbrSn;
    private Long bandId;
    private Long mbrId;
    private String bandJbttlCd;
    private String joinSttsCd;
    
    // DB와 타입 맞춤: date -> LocalDate
    private LocalDate joinYmd;
    private LocalDate whdwlYmd; 

    /*
     * 추가: 
     * 만약 응답에 회원 이름(name)이나 밴드 이름(bandName)이 필요하다면,
     * 해당 필드들을 JOIN하여 이 DTO에 추가할 수 있습니다.
     */
}