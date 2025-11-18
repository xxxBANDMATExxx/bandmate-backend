package com.bandmate.band.dto;

import lombok.Getter;
import lombok.Setter;

// 클라이언트가 밴드 멤버를 생성할 때 서버로 보내는 데이터
@Getter
@Setter
public class BandMemberRequestDTO {
    
    // 이 세 가지 필드는 클라이언트가 반드시 전송해야 함
    private Long bandId;      
    private Long mbrId;       
    private String bandJbttlCd; 

    /* * 주의: 
     * bandMbrSn (PK), joinSttsCd (가입 상태), joinYmd (가입일) 등은 
     * 서버나 DB에서 자동으로 처리해야 하므로 Request DTO에 포함하지 않습니다.
     */
}