package com.bandmate.guest.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuestRequestDTO {
    
    // 기본 정보
	private Long postNo;
	private Long guestRecruitmentPostNo;
	private Long mbrId;
	
    private String postTitle;                   // 제목
    private String postContent;                 // 내용
    
    
    // 선호 조건
    private String preferBeginAgeCd;            // 선호 시작 연령 코드
    private String preferEndAgeCd;              // 선호 종료 연령 코드
    private String gender;                      // 선호 성별 (mixed/male/female)
    private String province;                    // 시/도 코드 (11)
    private String district;                    // 시/군/구 코드 (1101)
    // 활동 정보
    private LocalDate scheduledDate;            // 활동 예정일 (actImdg)
    
    // 모집 포지션 ({"드럼": 2, "베이스": 1})
    private Map<String, Integer> position;      // 포지션 코드 : 인원수
    
    // 이미지 파일
    private List<MultipartFile> images;         // 이미지 파일들
    
    /**
     * 지역 코드 조합 메서드
     */
    public String getAreaCd() {
    	if (district != null && !district.isEmpty() && !"전국".equals(district)) {
            return district;
        }
        if (province != null && !province.isEmpty()) {
            return province; // 1100
        }
        return null;
    }
}