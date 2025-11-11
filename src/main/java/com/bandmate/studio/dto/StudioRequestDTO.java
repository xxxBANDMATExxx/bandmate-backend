package com.bandmate.studio.dto;

import java.time.LocalTime;
import java.util.List;

import lombok.Data;

@Data
public class StudioRequestDTO {

    // 스튜디오 기본 정보
	private Long studioId;
    private String studioName;
    private LocalTime studioBeginningTime;
    private LocalTime studioEndTime;
    private String studioTellephoneNumber;
    private String studioAddress;
    private String studioDetailAddress;
    private String PostStatusCode;
    
    // 방 리스트 (여러 개 한 번에 받기)
    private List<RoomDTO> rooms;
    
    // 시설 정보
    private List<String> facilityCodeList;
	
}
