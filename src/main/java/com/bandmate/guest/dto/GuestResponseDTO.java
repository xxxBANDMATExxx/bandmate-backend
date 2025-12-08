package com.bandmate.guest.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.bandmate.file.dto.FileResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuestResponseDTO {
    
    // 기본 정보
    private Long guestRecruitmentPostNo;        // 게스트 모집글 번호
    private Long postNo;                        // 게시글 번호
    private String postTitle;                   // 제목
    private String postContent;                 // 내용
    private String rcrmtCmplYn;					//  게스트 모집글 마감여부
    // 작성자 정보
    private Long mbrId;
    private String writerNickname;              // 작성자 닉네임
    private String writerProfileImg;            // 작성자 프로필 이미지
    private String writerEmail;					// 작성자 이메일
    
    // 선호 조건
    private String preferBeginAgeCd;            // 선호 시작 연령 코드
    private String preferEndAgeCd;              // 선호 종료 연령 코드
    private String ageRange;                    // 연령대 표시 (20대~30대)
    private String gender;                      // 선호 성별
    
    // 지역 정보
    private String areaCd;                      // 지역 코드 (1101)
    private String provinceName;                // 시/도 이름 (서울)
    private String districtName;                // 시/군/구 이름 (강남구)
    
    // 활동 정보
    private LocalDate actYmd;                  // 활동 예정일
    
    // 모집 포지션 정보
    private List<PositionInfoDTO> positions;    // 포지션 목록
    
    // 통계 정보
    private Integer viewCount;                  // 조회수
    private Integer likeCount;                  // 좋아요수
    private Integer applicationCount;           // 신청자 수
    
    // 등록 정보
    private LocalDateTime firstRegDate;         // 등록일
    private LocalDateTime lastModifyDate;  		// 수정일
    
    // 이미지
    private List<FileResponseDTO> images;       // 이미지 목록
    
    // 상태
    private String status;                      // 모집중/마감
    
    /**
     * 전체 주소 조합
     */
    public String getFullAddress() {
        if (provinceName != null && districtName != null) {
            return provinceName + " " + districtName;
        }
        return provinceName != null ? provinceName : "";
    }
}